import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ClinicService, UserService } from '../service';

@Component({
  selector: 'app-workspace',
  templateUrl: './workspace.component.html',
  styleUrls: ['./workspace.component.css']
})
export class WorkspaceComponent implements OnInit {
  patients: any[] = [];
  patientRecord: any = null;
  patientExaminations: any[] = [];
  employees: any[] = [];
  departments: any[] = [];
  rooms: any[] = [];
  examinationTypes: any[] = [];
  examinations: any[] = [];
  doctorDateFilter = '';
  doctorPatientSearch = '';
  patientDateFilter = '';
  patientStatusFilter = 'ALL';

  loading = false;
  activeTabIndex = 0;
  notice = '';
  noticeType: 'success' | 'error' = 'success';

  constructor(
    private clinicService: ClinicService,
    public userService: UserService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.loadWorkspace();
    this.route.queryParamMap.subscribe(params => {
      const tab = params.get('tab');
      this.activeTabIndex = this.resolveTabIndex(tab);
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

  get doctorScheduledExaminations(): any[] {
    if (!this.isDoctor || !this.doctorWorkerId) {
      return [];
    }

    return this.examinations
      .filter(examination => examination.doctorId === this.doctorWorkerId && examination.status === 'SCHEDULED')
      .filter(examination => this.matchesSelectedDate(examination.scheduledAt))
      .sort((left, right) => this.toTimestamp(left.scheduledAt) - this.toTimestamp(right.scheduledAt));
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

  get filteredPatientExaminations(): any[] {
    return this.patientExaminations
      .filter(examination => this.patientStatusFilter === 'ALL' || examination.status === this.patientStatusFilter)
      .filter(examination => this.matchesSelectedPatientDate(examination.scheduledAt))
      .sort((left, right) => this.toTimestamp(right.scheduledAt) - this.toTimestamp(left.scheduledAt));
  }

  get doctorAgendaGroups(): { dateLabel: string, items: any[] }[] {
    const groups = new Map<string, { dateLabel: string, items: any[] }>();

    this.doctorScheduledExaminations.forEach(examination => {
      const date = this.toDate(examination.scheduledAt);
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

      groups.get(groupKey)?.items.push(examination);
    });

    return Array.from(groups.values());
  }

  private loadWorkspace(): void {
    this.loading = true;
    this.notice = '';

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
        this.loading = false;
      },
      error: () => {
        this.examinations = [];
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
        this.loading = false;
      },
      error: () => {
        this.patientExaminations = [];
        this.loading = false;
      }
    });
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

  clearDoctorDateFilter(): void {
    this.doctorDateFilter = '';
  }

  clearPatientDateFilter(): void {
    this.patientDateFilter = '';
  }

  private resolveTabIndex(tab: string | null): number {
    if (this.isDoctor) {
      return tab === 'patients' ? 1 : 0;
    }

    if (this.isPatient) {
      return tab === 'examinations' ? 1 : 0;
    }

    switch (tab) {
      case 'employees':
        return 1;
      case 'examinations':
        return 2;
      case 'organization':
        return 3;
      case 'patients':
      default:
        return 0;
    }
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

  private matchesSelectedDate(value: any): boolean {
    if (!this.doctorDateFilter) {
      return true;
    }

    const date = this.toDate(value);
    if (!date) {
      return false;
    }

    const currentDate = `${date.getFullYear()}-${this.pad(date.getMonth() + 1)}-${this.pad(date.getDate())}`;
    return currentDate === this.doctorDateFilter;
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
