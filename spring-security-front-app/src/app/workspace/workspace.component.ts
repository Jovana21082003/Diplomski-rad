import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ClinicService, UserService } from '../service';
import { FormKind, WorkspaceFormSavedEvent } from '../workspace-form/workspace-form.component';

type WorkspaceSection = 'record' | 'schedule' | 'patients' | 'employees' | 'examinations' | 'operations' | 'organization';

interface SidebarSection {
  key: WorkspaceSection;
  label: string;
  description: string;
}

interface QuickAction {
  kind: FormKind;
  label: string;
}

@Component({
  selector: 'app-workspace',
  templateUrl: './workspace.component.html',
  styleUrls: ['./workspace.component.css']
})
export class WorkspaceComponent implements OnInit {
  patients: any[] = [];
  patientRecord: any = null;
  patientExaminations: any[] = [];
  patientOperations: any[] = [];
  employees: any[] = [];
  departments: any[] = [];
  rooms: any[] = [];
  examinationTypes: any[] = [];
  examinations: any[] = [];
  operations: any[] = [];
  scheduleDateFilter = '';
  scheduleTypeFilter: 'ALL' | 'EXAMINATION' | 'OPERATION' = 'ALL';
  doctorPatientSearch = '';
  patientDateFilter = '';
  patientStatusFilter = 'ALL';

  loading = false;
  activeSection: WorkspaceSection = 'patients';
  openFormKind: FormKind | null = null;
  notice = '';
  noticeType: 'success' | 'error' = 'success';

  constructor(
    private clinicService: ClinicService,
    public userService: UserService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadWorkspace();
    this.route.queryParamMap.subscribe(params => {
      const nextSection = this.resolveSection(params.get('tab'));
      const nextForm = this.resolveForm(params.get('form'));

      this.activeSection = nextSection;
      this.openFormKind = nextForm && this.sectionForForm(nextForm) === nextSection ? nextForm : null;
    });
  }

  get currentUser(): any {
    return this.userService.currentUser;
  }

  get canManageAdmin(): boolean {
    return this.userService.hasRole('ROLE_ADMIN');
  }

  get canManageExaminationTypes(): boolean {
    return this.userService.hasRole('ROLE_ADMINISTRATIVE_WORKER');
  }

  get isDoctor(): boolean {
    return this.userService.hasRole('ROLE_DOCTOR');
  }

  get isPatient(): boolean {
    return this.userService.hasRole('ROLE_PATIENT');
  }

  get doctorWorkerId(): number | null {
    return this.currentUser?.worker?.id || null;
  }

  get visibleSections(): SidebarSection[] {
    if (this.isPatient) {
      return [
        { key: 'record', label: 'Moj karton', description: 'Lični podaci i izveštaji' },
        { key: 'schedule', label: 'Moj raspored', description: 'Pregledi i operacije na jednom mestu' }
      ];
    }

    if (this.isDoctor) {
      return [
        { key: 'schedule', label: 'Moj raspored', description: 'Pregledi i operacije na jednom mestu' },
        { key: 'patients', label: 'Pacijenti', description: 'Pretraga i kartoni pacijenata' }
      ];
    }

    const sections: SidebarSection[] = [
      { key: 'patients', label: 'Pacijenti', description: 'Osnovni podaci i kartoni' },
      { key: 'employees', label: 'Radnici', description: 'Zaposleni i njihove uloge' },
      { key: 'examinations', label: 'Pregledi', description: 'Zakazivanja i statusi termina' },
      { key: 'operations', label: 'Operacije', description: 'Timovi, avansi i potvrde' }
    ];

    if (this.canManageAdmin || this.canManageExaminationTypes) {
      sections.push({ key: 'organization', label: 'Organizacija', description: 'Vrste, odeljenja i prostorije' });
    }

    return sections;
  }

  get quickActions(): QuickAction[] {
    const actions: QuickAction[] = [];

    if (this.canManageAdmin) {
      actions.push(
        { kind: 'patient', label: 'Dodaj pacijenta' },
        { kind: 'employee', label: 'Dodaj radnika' },
        { kind: 'examination', label: 'Zakaži pregled' },
        { kind: 'operation', label: 'Planiraj operaciju' },
        { kind: 'department', label: 'Novo odeljenje' },
        { kind: 'room', label: 'Nova prostorija' }
      );
    }

    if (this.canManageAdmin || this.canManageExaminationTypes) {
      actions.push({ kind: 'examination-type', label: 'Nova vrsta pregleda' });
    }

    return actions;
  }

  get filteredDoctorPatients(): any[] {
    const term = this.normalize(this.doctorPatientSearch);
    if (!term) {
      return this.patients;
    }

    return this.patients.filter(patient => {
      const fullName = this.normalize(`${patient.firstName} ${patient.lastName}`);
      return fullName.includes(term);
    });
  }

  get scheduleGroups(): { dateLabel: string, items: any[] }[] {
    const groups = new Map<string, { dateLabel: string, items: any[] }>();

    this.scheduleItems.forEach(item => {
      const date = this.toDate(item.scheduledAt);
      if (!date) {
        return;
      }

      const groupKey = `${date.getFullYear()}-${date.getMonth()}-${date.getDate()}`;
      if (!groups.has(groupKey)) {
        groups.set(groupKey, {
          dateLabel: new Intl.DateTimeFormat('sr-Latn-RS', {
            weekday: 'long',
            day: '2-digit',
            month: 'long'
          }).format(date),
          items: []
        });
      }

      groups.get(groupKey)?.items.push(item);
    });

    return Array.from(groups.values());
  }

  get scheduleItems(): any[] {
    const items = this.isPatient ? this.buildPatientScheduleItems() : this.buildDoctorScheduleItems();

    return items
      .filter(item => this.scheduleTypeFilter === 'ALL' || item.scheduleType === this.scheduleTypeFilter)
      .filter(item => this.matchesSelectedScheduleDate(item.scheduledAt))
      .sort((left, right) => this.toTimestamp(left.scheduledAt) - this.toTimestamp(right.scheduledAt));
  }

  get sortedOperations(): any[] {
    return [...this.operations]
      .sort((left, right) => this.toTimestamp(left.scheduledAt) - this.toTimestamp(right.scheduledAt));
  }

  get filteredPatientExaminations(): any[] {
    return this.patientExaminations
      .filter(examination => this.patientStatusFilter === 'ALL' || examination.status === this.patientStatusFilter)
      .filter(examination => this.matchesSelectedPatientDate(examination.scheduledAt))
      .sort((left, right) => this.toTimestamp(right.scheduledAt) - this.toTimestamp(left.scheduledAt));
  }

  selectSection(section: WorkspaceSection): void {
    this.activeSection = section;

    if (this.openFormKind && this.sectionForForm(this.openFormKind) !== section) {
      this.openFormKind = null;
    }

    this.syncQueryParams();
  }

  openInlineForm(kind: FormKind): void {
    if (!this.canOpenKind(kind)) {
      return;
    }

    this.activeSection = this.sectionForForm(kind);
    this.openFormKind = kind;
    this.syncQueryParams();
  }

  closeInlineForm(): void {
    this.openFormKind = null;
    this.syncQueryParams();
  }

  onFormSaved(event: WorkspaceFormSavedEvent): void {
    this.openFormKind = null;
    this.activeSection = this.resolveSection(event.tab);
    this.flash(event.message, 'success');
    this.syncQueryParams();
    this.loadWorkspace();
  }

  confirmAdvancePayment(operation: any): void {
    this.clinicService.confirmOperationAdvancePayment(operation.id, { paid: true }).subscribe({
      next: () => {
        this.flash('Avans je evidentiran kao plaćen.', 'success');
        this.loadWorkspace();
      },
      error: (error) => this.flash(this.extractMessage(error, 'Potvrda avansa nije uspela.'), 'error')
    });
  }

  confirmOperation(operation: any): void {
    this.clinicService.confirmOperation(operation.id).subscribe({
      next: () => {
        this.flash('Operacija je uspešno potvrđena.', 'success');
        this.loadWorkspace();
      },
      error: (error) => this.flash(this.extractMessage(error, 'Potvrda operacije nije uspela.'), 'error')
    });
  }

  cancelOperation(operation: any): void {
    this.clinicService.cancelOperation(operation.id, {}).subscribe({
      next: () => {
        this.flash('Operacija je otkazana.', 'success');
        this.loadWorkspace();
      },
      error: (error) => this.flash(this.extractMessage(error, 'Otkazivanje operacije nije uspelo.'), 'error')
    });
  }

  openOperationDetails(operation: any): void {
    if (!operation?.id) {
      return;
    }

    this.router.navigate(['/workspace/operations', operation.id]);
  }

  cancelExamination(examination: any): void {
    this.clinicService.cancelExamination(examination.id, {}).subscribe({
      next: () => {
        this.flash('Pregled je otkazan.', 'success');
        this.loadWorkspace();
      },
      error: (error) => this.flash(this.extractMessage(error, 'Otkazivanje pregleda nije uspelo.'), 'error')
    });
  }

  trackById(index: number, item: any): number {
    return item.id;
  }

  formatSchedule(value: any): string {
    const date = this.toDate(value);
    if (!date) {
      return '—';
    }

    return new Intl.DateTimeFormat('sr-Latn-RS', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  }

  formatTime(value: any): string {
    const date = this.toDate(value);
    if (!date) {
      return '—';
    }

    return new Intl.DateTimeFormat('sr-Latn-RS', {
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  }

  clearScheduleDateFilter(): void {
    this.scheduleDateFilter = '';
  }

  clearPatientDateFilter(): void {
    this.patientDateFilter = '';
  }

  private loadWorkspace(): void {
    this.loading = true;

    if (this.isPatient) {
      this.loadPatientWorkspace();
      return;
    }

    this.clinicService.getPatients().subscribe({
      next: (patients) => this.patients = patients,
      error: () => this.patients = []
    });

    this.clinicService.getEmployees().subscribe({
      next: (employees) => this.employees = employees,
      error: () => this.employees = []
    });

    this.clinicService.getDepartments().subscribe({
      next: (departments) => this.departments = departments,
      error: () => this.departments = []
    });

    this.clinicService.getRooms().subscribe({
      next: (rooms) => this.rooms = rooms,
      error: () => this.rooms = []
    });

    this.clinicService.getExaminationTypes().subscribe({
      next: (types) => this.examinationTypes = types,
      error: () => this.examinationTypes = []
    });

    this.clinicService.getExaminations().subscribe({
      next: (examinations) => {
        this.examinations = examinations;
        this.clinicService.getOperations().subscribe({
          next: (operations) => {
            this.operations = operations;
            this.loading = false;
          },
          error: () => {
            this.operations = [];
            this.loading = false;
          }
        });
      },
      error: () => {
        this.examinations = [];
        this.operations = [];
        this.loading = false;
      }
    });
  }

  private loadPatientWorkspace(): void {
    this.clinicService.getMyMedicalRecord().subscribe({
      next: (record) => this.patientRecord = record,
      error: () => this.patientRecord = null
    });

    this.clinicService.getMyExaminations().subscribe({
      next: (examinations) => {
        this.patientExaminations = examinations;
        this.clinicService.getOperations().subscribe({
          next: (operations) => {
            this.operations = operations;
            this.patientOperations = operations;
            this.loading = false;
          },
          error: () => {
            this.operations = [];
            this.patientOperations = [];
            this.loading = false;
          }
        });
      },
      error: () => {
        this.patientExaminations = [];
        this.operations = [];
        this.patientOperations = [];
        this.loading = false;
      }
    });
  }

  private resolveSection(tab: string | null): WorkspaceSection {
    const visibleKeys = this.visibleSections.map(section => section.key);
    const requested = tab as WorkspaceSection | null;

    if (requested && visibleKeys.includes(requested)) {
      return requested;
    }

    return this.visibleSections[0]?.key || 'patients';
  }

  private resolveForm(value: string | null): FormKind | null {
    if (!value) {
      return null;
    }

    const nextKind = value as FormKind;
    return this.canOpenKind(nextKind) ? nextKind : null;
  }

  private canOpenKind(kind: FormKind): boolean {
    if (kind === 'examination-type') {
      return this.canManageAdmin || this.canManageExaminationTypes;
    }

    return this.canManageAdmin;
  }

  private sectionForForm(kind: FormKind): WorkspaceSection {
    switch (kind) {
      case 'patient':
        return 'patients';
      case 'employee':
        return 'employees';
      case 'examination':
        return 'examinations';
      case 'operation':
        return 'operations';
      case 'department':
      case 'room':
      case 'examination-type':
        return 'organization';
      default:
        return 'patients';
    }
  }

  private syncQueryParams(): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        tab: this.activeSection,
        form: this.openFormKind || null
      },
      queryParamsHandling: 'merge'
    });
  }

  private flash(message: string, type: 'success' | 'error'): void {
    this.notice = message;
    this.noticeType = type;
  }

  private extractMessage(error: any, fallback: string): string {
    return error?.error?.message || error?.message || fallback;
  }

  private toDate(value: any): Date | null {
    if (!value) {
      return null;
    }

    if (Array.isArray(value)) {
      const [year, month, day, hour = 0, minute = 0, second = 0] = value;
      return new Date(year, month - 1, day, hour, minute, second);
    }

    return new Date(value);
  }

  private toTimestamp(value: any): number {
    const date = this.toDate(value);
    return date ? date.getTime() : 0;
  }

  private matchesSelectedScheduleDate(value: any): boolean {
    if (!this.scheduleDateFilter) {
      return true;
    }

    const date = this.toDate(value);
    if (!date) {
      return false;
    }

    const currentDate = `${date.getFullYear()}-${this.pad(date.getMonth() + 1)}-${this.pad(date.getDate())}`;
    return currentDate === this.scheduleDateFilter;
  }

  private matchesSelectedPatientDate(value: any): boolean {
    if (!this.patientDateFilter) {
      return true;
    }

    const date = this.toDate(value);
    if (!date) {
      return false;
    }

    const currentDate = `${date.getFullYear()}-${this.pad(date.getMonth() + 1)}-${this.pad(date.getDate())}`;
    return currentDate === this.patientDateFilter;
  }

  private buildDoctorScheduleItems(): any[] {
    if (!this.isDoctor || !this.doctorWorkerId) {
      return [];
    }

    const examinationItems = this.examinations
      .filter(examination => examination.doctorId === this.doctorWorkerId)
      .filter(examination => examination.status === 'SCHEDULED')
      .map(examination => ({
        ...examination,
        scheduleType: 'EXAMINATION',
        scheduleLabel: examination.examinationTypeName || examination.examinationKind,
        scheduleRoute: ['/workspace/examinations', examination.id]
      }));

    const operationItems = this.operations
      .filter(operation => Array.isArray(operation.doctorIds) && operation.doctorIds.includes(this.doctorWorkerId))
      .filter(operation => operation.status === 'CONFIRMED' || operation.status === 'COMPLETED')
      .map(operation => ({
        ...operation,
        scheduleType: 'OPERATION',
        scheduleLabel: `Operacija · ${operation.roomLabel}`,
        scheduleRoute: ['/workspace/operations', operation.id]
      }));

    return [...examinationItems, ...operationItems];
  }

  private buildPatientScheduleItems(): any[] {
    const examinationItems = this.patientExaminations
      .filter(examination => this.patientStatusFilter === 'ALL' || examination.status === this.patientStatusFilter)
      .map(examination => ({
        ...examination,
        scheduleType: 'EXAMINATION',
        scheduleLabel: examination.examinationTypeName || examination.examinationKind
      }));

    const operationItems = this.patientOperations
      .map(operation => ({
        ...operation,
        scheduleType: 'OPERATION',
        scheduleLabel: `Operacija · ${operation.roomLabel}`
      }));

    return [...examinationItems, ...operationItems];
  }

  private normalize(value: string): string {
    return value
      .toLocaleLowerCase('sr-Latn-RS')
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '');
  }

  private pad(value: number): string {
    return value.toString().padStart(2, '0');
  }
}
