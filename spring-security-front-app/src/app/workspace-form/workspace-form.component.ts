import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ClinicService, UserService } from '../service';

type FormKind = 'patient' | 'employee' | 'examination' | 'department' | 'room' | 'examination-type';

@Component({
  selector: 'app-workspace-form',
  templateUrl: './workspace-form.component.html',
  styleUrls: ['./workspace-form.component.css']
})
export class WorkspaceFormComponent implements OnInit {
  formKind: FormKind | '' = '';
  form!: FormGroup;

  patients: any[] = [];
  employees: any[] = [];
  departments: any[] = [];
  rooms: any[] = [];
  examinationTypes: any[] = [];

  loading = true;
  saving = false;
  notice = '';
  noticeType: 'success' | 'error' = 'success';

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private clinicService: ClinicService,
    public userService: UserService
  ) {}

  ngOnInit(): void {
    if (!this.userService.currentUser) {
      this.userService.getMyInfo().subscribe({
        next: () => this.initializePage(),
        error: () => this.router.navigate(['/login'])
      });
      return;
    }

    this.initializePage();
  }

  private initializePage(): void {
    const kind = this.route.snapshot.paramMap.get('kind') as FormKind | null;

    if (!kind || !this.isSupportedKind(kind)) {
      this.router.navigate(['/workspace']);
      return;
    }

    this.formKind = kind;

    if (!this.canAccessKind(kind)) {
      this.router.navigate(['/workspace']);
      return;
    }

    this.buildForm();
    this.loadDependencies();
  }

  get canManageAdmin(): boolean {
    return this.userService.hasRole('ROLE_ADMIN');
  }

  get canManageExaminationTypes(): boolean {
    return this.userService.hasRole('ROLE_ADMINISTRATIVE_WORKER');
  }

  get pageTitle(): string {
    return {
      patient: 'Dodaj pacijenta',
      employee: 'Dodaj radnika',
      examination: 'Zakaži pregled',
      department: 'Dodaj odeljenje',
      room: 'Dodaj prostoriju',
      'examination-type': 'Dodaj vrstu pregleda'
    }[this.formKind as FormKind];
  }

  get pageDescription(): string {
    return {
      patient: 'Unesi osnovne podatke, a karton će biti automatski kreiran na backendu.',
      employee: 'Kreiraj novi nalog i poveži ga sa odgovarajućom vrstom zaposlenog.',
      examination: 'Zakazivanje koristi backend provere za lekara, pacijenta, tehničara i ordinaciju.',
      department: 'Dodaj novo odeljenje koje će biti dostupno pri dodeli radnika i prostorija.',
      room: 'Kreiraj sobu, salu ili ordinaciju i poveži je sa odeljenjem.',
      'examination-type': 'Održavaj šifarnik vrsta pregleda i njihovo trajanje.'
    }[this.formKind as FormKind];
  }

  get submitLabel(): string {
    return {
      patient: 'Sačuvaj pacijenta',
      employee: 'Sačuvaj radnika',
      examination: 'Sačuvaj pregled',
      department: 'Sačuvaj odeljenje',
      room: 'Sačuvaj prostoriju',
      'examination-type': 'Sačuvaj vrstu pregleda'
    }[this.formKind as FormKind];
  }

  get doctorOptions(): any[] {
    return this.employees.filter(employee => employee.medicalStaffType === 'DOCTOR');
  }

  get nurseOptions(): any[] {
    return this.employees.filter(employee => employee.medicalStaffType === 'MEDICAL_TECHNICIAN');
  }

  get ordinationOptions(): any[] {
    return this.rooms.filter(room => room.roomType === 'ORDINATION');
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.notice = '';

    const request = this.resolveSubmitRequest();
    if (!request) {
      this.saving = false;
      return;
    }

    request.subscribe({
      next: () => this.router.navigate(['/workspace'], { queryParams: { tab: this.redirectTab() } }),
      error: (error: any) => {
        this.saving = false;
        this.flash(this.extractMessage(error, 'Čuvanje podataka nije uspelo.'), 'error');
      }
    });
  }

  backToWorkspace(): void {
    this.router.navigate(['/workspace'], { queryParams: { tab: this.redirectTab() } });
  }

  isDoctorFlow(): boolean {
    return this.form.get('employeeCategory')?.value === 'MEDICAL'
      && this.form.get('medicalStaffType')?.value === 'DOCTOR';
  }

  isTechnicianFlow(): boolean {
    return this.form.get('employeeCategory')?.value === 'MEDICAL'
      && this.form.get('medicalStaffType')?.value === 'MEDICAL_TECHNICIAN';
  }

  isMedicalEmployee(): boolean {
    return this.form.get('employeeCategory')?.value === 'MEDICAL';
  }

  isGeneralExam(): boolean {
    return this.form.get('examinationKind')?.value === 'GENERAL';
  }

  private isSupportedKind(kind: string): kind is FormKind {
    return ['patient', 'employee', 'examination', 'department', 'room', 'examination-type'].includes(kind);
  }

  private canAccessKind(kind: FormKind): boolean {
    if (kind === 'examination-type') {
      return this.canManageAdmin || this.canManageExaminationTypes;
    }

    return this.canManageAdmin;
  }

  private buildForm(): void {
    switch (this.formKind) {
      case 'patient':
        this.form = this.fb.group({
          jmbg: ['', [Validators.required, Validators.minLength(13), Validators.maxLength(13)]],
          firstName: ['', Validators.required],
          lastName: ['', Validators.required],
          email: [''],
          phone: [''],
          gender: ['FEMALE', Validators.required]
        });
        break;
      case 'employee':
        this.form = this.fb.group({
          username: ['', Validators.required],
          password: ['123', Validators.required],
          firstName: ['', Validators.required],
          lastName: ['', Validators.required],
          email: [''],
          employeeCategory: ['MEDICAL', Validators.required],
          medicalStaffType: ['DOCTOR'],
          nonMedicalStaffType: ['ADMINISTRATIVE_WORKER'],
          professionalTitle: [''],
          educationLevel: [''],
          departmentId: [1],
          specialization: [''],
          subspecialization: [''],
          profile: [''],
          supervisorId: [null]
        });
        this.form.get('employeeCategory')?.valueChanges.subscribe(() => this.resetEmployeeSpecificFields());
        this.form.get('medicalStaffType')?.valueChanges.subscribe(() => this.resetEmployeeSpecificFields());
        break;
      case 'examination':
        this.form = this.fb.group({
          patientId: [null, Validators.required],
          doctorId: [null, Validators.required],
          nurseId: [null],
          examinationKind: ['GENERAL', Validators.required],
          examinationTypeId: [null],
          roomId: [1, Validators.required],
          scheduledAt: ['', Validators.required],
          durationMinutes: [45],
          operationMessage: [''],
          asaClassification: ['ASA_I']
        });
        this.form.get('examinationKind')?.valueChanges.subscribe(() => this.resetExaminationSpecificFields());
        break;
      case 'department':
        this.form = this.fb.group({
          name: ['', Validators.required],
          location: ['']
        });
        break;
      case 'room':
        this.form = this.fb.group({
          label: ['', Validators.required],
          roomType: ['ORDINATION', Validators.required],
          departmentId: [1, Validators.required]
        });
        break;
      case 'examination-type':
        this.form = this.fb.group({
          name: ['', Validators.required],
          description: [''],
          durationMinutes: [30, [Validators.required, Validators.min(1)]]
        });
        break;
    }
  }

  private loadDependencies(): void {
    const needsEmployees = this.formKind === 'employee' || this.formKind === 'examination';
    const needsDepartments = this.formKind === 'employee' || this.formKind === 'room';
    const needsPatients = this.formKind === 'examination';
    const needsRooms = this.formKind === 'examination';
    const needsExaminationTypes = this.formKind === 'examination';

    forkJoin({
      patients: needsPatients ? this.clinicService.getPatients().pipe(catchError(() => of([]))) : of([]),
      employees: needsEmployees ? this.clinicService.getEmployees().pipe(catchError(() => of([]))) : of([]),
      departments: needsDepartments ? this.clinicService.getDepartments().pipe(catchError(() => of([]))) : of([]),
      rooms: needsRooms ? this.clinicService.getRooms().pipe(catchError(() => of([]))) : of([]),
      examinationTypes: needsExaminationTypes ? this.clinicService.getExaminationTypes().pipe(catchError(() => of([]))) : of([])
    }).subscribe({
      next: ({ patients, employees, departments, rooms, examinationTypes }) => {
        this.patients = patients;
        this.employees = employees;
        this.departments = departments;
        this.rooms = rooms;
        this.examinationTypes = examinationTypes;
        this.applyDefaultSelections();
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.flash('Učitavanje pomoćnih podataka nije uspelo.', 'error');
      }
    });
  }

  private applyDefaultSelections(): void {
    if (this.formKind === 'employee') {
      if (this.departments.length) {
        this.form.patchValue({ departmentId: this.departments[0].id }, { emitEvent: false });
      }
      if (this.employees.length) {
        this.form.patchValue({ supervisorId: this.employees[0].id }, { emitEvent: false });
      }
    }

    if (this.formKind === 'room' && this.departments.length) {
      this.form.patchValue({ departmentId: this.departments[0].id }, { emitEvent: false });
    }

    if (this.formKind === 'examination') {
      this.form.patchValue({
        patientId: this.patients[0]?.id || null,
        doctorId: this.doctorOptions[0]?.id || null,
        nurseId: null,
        roomId: this.ordinationOptions[0]?.id || null,
        examinationTypeId: this.examinationTypes[0]?.id || null
      }, { emitEvent: false });
    }
  }

  private resolveSubmitRequest(): any {
    switch (this.formKind) {
      case 'patient':
        return this.clinicService.createPatient(this.form.value);
      case 'employee':
        return this.clinicService.createEmployee(this.normalizeEmployeePayload());
      case 'examination':
        return this.clinicService.createExamination(this.normalizeExaminationPayload());
      case 'department':
        return this.clinicService.createDepartment(this.form.value);
      case 'room':
        return this.clinicService.createRoom(this.form.value);
      case 'examination-type':
        return this.clinicService.createExaminationType(this.form.value);
      default:
        return null;
    }
  }

  private normalizeEmployeePayload(): any {
    const payload = { ...this.form.value };

    if (payload.employeeCategory === 'MEDICAL') {
      payload.nonMedicalStaffType = null;
      if (payload.medicalStaffType === 'DOCTOR') {
        payload.profile = null;
      } else {
        payload.specialization = null;
        payload.subspecialization = null;
      }
    } else {
      payload.medicalStaffType = null;
      payload.professionalTitle = null;
      payload.educationLevel = null;
      payload.departmentId = null;
      payload.specialization = null;
      payload.subspecialization = null;
      payload.profile = null;
    }

    return payload;
  }

  private normalizeExaminationPayload(): any {
    const payload = {
      ...this.form.value,
      scheduledById: this.userService.currentUser?.worker?.id
    };

    if (payload.nurseId === '' || payload.nurseId === null) {
      delete payload.nurseId;
    }

    if (payload.examinationKind === 'GENERAL') {
      payload.durationMinutes = null;
      payload.operationMessage = null;
      payload.asaClassification = null;
    } else {
      payload.examinationTypeId = null;
    }

    return payload;
  }

  private resetEmployeeSpecificFields(): void {
    if (this.form.get('employeeCategory')?.value === 'NON_MEDICAL') {
      this.form.patchValue({
        professionalTitle: '',
        educationLevel: '',
        departmentId: null,
        specialization: '',
        subspecialization: '',
        profile: ''
      }, { emitEvent: false });
    } else if (this.form.get('medicalStaffType')?.value === 'DOCTOR') {
      this.form.patchValue({ profile: '' }, { emitEvent: false });
    } else {
      this.form.patchValue({ specialization: '', subspecialization: '' }, { emitEvent: false });
    }
  }

  private resetExaminationSpecificFields(): void {
    if (this.isGeneralExam()) {
      this.form.patchValue({
        durationMinutes: 45,
        operationMessage: '',
        asaClassification: 'ASA_I'
      }, { emitEvent: false });
    } else {
      this.form.patchValue({ examinationTypeId: null }, { emitEvent: false });
    }
  }

  private redirectTab(): string {
    switch (this.formKind) {
      case 'patient':
        return 'patients';
      case 'employee':
        return 'employees';
      case 'examination':
        return 'examinations';
      case 'department':
      case 'room':
      case 'examination-type':
        return 'organization';
      default:
        return 'patients';
    }
  }

  private flash(message: string, type: 'success' | 'error'): void {
    this.notice = message;
    this.noticeType = type;
  }

  private extractMessage(error: any, fallback: string): string {
    return error?.error?.message || error?.message || fallback;
  }
}
