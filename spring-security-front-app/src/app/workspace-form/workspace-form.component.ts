import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ClinicService, UserService } from '../service';

export type FormKind = 'patient' | 'employee' | 'examination' | 'operation' | 'department' | 'room' | 'examination-type';

export interface WorkspaceFormSavedEvent {
  kind: FormKind;
  tab: string;
  message: string;
}

@Component({
  selector: 'app-workspace-form',
  templateUrl: './workspace-form.component.html',
  styleUrls: ['./workspace-form.component.css']
})
export class WorkspaceFormComponent implements OnInit, OnChanges {
  @Input() kind: FormKind | null = null;
  @Input() embedded = false;
  @Output() closeRequested = new EventEmitter<void>();
  @Output() saved = new EventEmitter<WorkspaceFormSavedEvent>();

  formKind: FormKind | '' = '';
  form!: FormGroup;

  patients: any[] = [];
  employees: any[] = [];
  departments: any[] = [];
  rooms: any[] = [];
  examinationTypes: any[] = [];
  operations: any[] = [];

  loading = true;
  saving = false;
  notice = '';
  noticeType: 'success' | 'error' = 'success';
  fieldErrors: Record<string, string> = {};
  showPassword = false;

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

  ngOnChanges(changes: SimpleChanges): void {
    if (!this.embedded || !changes['kind'] || changes['kind'].firstChange || !this.userService.currentUser) {
      return;
    }

    const nextKind = changes['kind'].currentValue as FormKind | null;
    if (nextKind) {
      this.setupKind(nextKind);
    }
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
      operation: 'Kreiraj operaciju',
      department: 'Dodaj odeljenje',
      room: 'Dodaj prostoriju',
      'examination-type': 'Dodaj vrstu pregleda'
    }[this.formKind as FormKind];
  }

  get pageDescription(): string {
    return {
      patient: 'Unesi osnovne podatke i pristupne podatke, a backend će odmah kreirati nalog i elektronski karton.',
      employee: 'Kreiraj novi nalog i poveži ga sa odgovarajućom vrstom zaposlenog.',
      examination: 'Zakazivanje koristi backend provere za lekara, pacijenta, tehničara i ordinaciju.',
      operation: 'Operacija prolazi kroz timsku proveru, avans i potvrdu iz preoperativnog pregleda pre konačne potvrde.',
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
      operation: 'Sačuvaj operaciju',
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

  get hallOptions(): any[] {
    return this.rooms.filter(room => room.roomType === 'HALL');
  }

  get operationDoctorOptions(): any[] {
    return this.employees.filter(employee => employee.medicalStaffType === 'DOCTOR');
  }

  get operationNurseOptions(): any[] {
    return this.employees.filter(employee => employee.medicalStaffType === 'MEDICAL_TECHNICIAN');
  }

  get selectedOperationDoctorIds(): number[] {
    return this.form?.get('doctorIds')?.value || [];
  }

  get selectedOperationNurseIds(): number[] {
    return this.form?.get('nurseIds')?.value || [];
  }

  get preoperativeOperationOptions(): any[] {
    const patientId = this.form?.get('patientId')?.value;
    return this.operations
      .filter(operation => operation.status === 'PENDING_CONFIRMATION')
      .filter(operation => !patientId || operation.patientId === patientId)
      .sort((left, right) => this.toTimestamp(left.scheduledAt) - this.toTimestamp(right.scheduledAt));
  }

  submit(): void {
    this.clearErrors();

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
      next: () => {
        this.saving = false;
        const event: WorkspaceFormSavedEvent = {
          kind: this.formKind as FormKind,
          tab: this.redirectTab(),
          message: this.successMessage()
        };

        if (this.embedded) {
          this.saved.emit(event);
          return;
        }

        this.router.navigate(['/workspace'], {
          queryParams: { tab: event.tab }
        });
      },
      error: (error: any) => {
        this.saving = false;
        this.applyBackendErrors(error);
        this.flash(this.extractMessage(error, 'Čuvanje podataka nije uspelo.'), 'error');
      }
    });
  }

  dismiss(): void {
    if (this.embedded) {
      this.closeRequested.emit();
      return;
    }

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

  hasFieldError(controlName: string): boolean {
    const control = this.form?.get(controlName);
    if (!control) {
      return false;
    }

    return Boolean(this.fieldErrors[controlName]) || (control.invalid && (control.touched || control.dirty));
  }

  getFieldError(controlName: string): string {
    if (this.fieldErrors[controlName]) {
      return this.fieldErrors[controlName];
    }

    const control = this.form?.get(controlName);
    if (!control || (!control.touched && !control.dirty)) {
      return '';
    }

    if (control.hasError('required')) {
      return 'Ovo polje je obavezno.';
    }

    if (control.hasError('email')) {
      return 'Unesi ispravnu email adresu.';
    }

    if (control.hasError('minlength')) {
      return `Minimalna dužina je ${control.getError('minlength').requiredLength} karaktera.`;
    }

    if (control.hasError('maxlength')) {
      return `Maksimalna dužina je ${control.getError('maxlength').requiredLength} karaktera.`;
    }

    if (control.hasError('min')) {
      return `Vrednost mora biti najmanje ${control.getError('min').min}.`;
    }

    if (control.hasError('pattern')) {
      return this.resolvePatternError(controlName);
    }

    if (control.hasError('futureDateTime')) {
      return 'Termin mora biti u budućnosti.';
    }

    return 'Proveri unesenu vrednost.';
  }

  private initializePage(): void {
    const kind = this.embedded
      ? this.kind
      : this.route.snapshot.paramMap.get('kind') as FormKind | null;

    if (!kind || !this.isSupportedKind(kind)) {
      this.router.navigate(['/workspace']);
      return;
    }

    this.setupKind(kind);
  }

  private setupKind(kind: FormKind): void {
    if (!this.canAccessKind(kind)) {
      if (!this.embedded) {
        this.router.navigate(['/workspace']);
      }
      return;
    }

    this.loading = true;
    this.saving = false;
    this.notice = '';
    this.clearErrors();
    this.formKind = kind;
    this.showPassword = false;
    this.buildForm();
    this.loadDependencies();
  }

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  private isSupportedKind(kind: string): kind is FormKind {
    return ['patient', 'employee', 'examination', 'operation', 'department', 'room', 'examination-type'].includes(kind);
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
          username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(64)]],
          password: ['123', [Validators.required, Validators.minLength(3), Validators.maxLength(128)]],
          jmbg: ['', [Validators.required, Validators.pattern(/^\d{13}$/)]],
          firstName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
          lastName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
          email: ['', [Validators.maxLength(120), Validators.email]],
          phone: ['', [Validators.pattern(/^\+?[0-9][0-9\-\/ ]{5,19}$/)]],
          gender: ['FEMALE', Validators.required]
        });
        break;
      case 'employee':
        this.form = this.fb.group({
          username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(64)]],
          password: ['123', [Validators.required, Validators.minLength(3), Validators.maxLength(128)]],
          firstName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
          lastName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
          email: ['', [Validators.maxLength(120), Validators.email]],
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
        this.form.get('employeeCategory')?.valueChanges.subscribe(() => {
          this.resetEmployeeSpecificFields();
          this.applyEmployeeValidators();
        });
        this.form.get('medicalStaffType')?.valueChanges.subscribe(() => {
          this.resetEmployeeSpecificFields();
          this.applyEmployeeValidators();
        });
        this.applyEmployeeValidators();
        break;
      case 'examination':
        this.form = this.fb.group({
          patientId: [null, Validators.required],
          doctorId: [null, Validators.required],
          nurseId: [null],
          examinationKind: ['GENERAL', Validators.required],
          examinationTypeId: [null],
          roomId: [1, Validators.required],
          scheduledAt: ['', [Validators.required, this.futureDateTimeValidator()]],
          durationMinutes: [45],
          operationId: [null],
          operationMessage: [''],
          asaClassification: ['ASA_I']
        });
        this.form.get('examinationKind')?.valueChanges.subscribe(() => {
          this.resetExaminationSpecificFields();
          this.applyExaminationValidators();
        });
        this.form.get('patientId')?.valueChanges.subscribe(() => {
          if (!this.isGeneralExam()) {
            this.syncOperationSelection();
          }
        });
        this.applyExaminationValidators();
        break;
      case 'operation':
        this.form = this.fb.group({
          patientId: [null, Validators.required],
          roomId: [null, Validators.required],
          scheduledAt: ['', [Validators.required, this.futureDateTimeValidator()]],
          durationMinutes: [120, [Validators.required, Validators.min(30), Validators.max(720)]],
          advanceAmount: [15000, [Validators.required, Validators.min(1)]],
          doctorIds: [[], Validators.required],
          nurseIds: [[], Validators.required]
        });
        break;
      case 'department':
        this.form = this.fb.group({
          name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
          location: ['', [Validators.maxLength(160)]]
        });
        break;
      case 'room':
        this.form = this.fb.group({
          label: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
          roomType: ['ORDINATION', Validators.required],
          departmentId: [1, Validators.required]
        });
        break;
      case 'examination-type':
        this.form = this.fb.group({
          name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
          description: ['', [Validators.maxLength(500)]],
          durationMinutes: [30, [Validators.required, Validators.min(1), Validators.max(480)]]
        });
        break;
    }
  }

  private loadDependencies(): void {
    const needsEmployees = this.formKind === 'employee' || this.formKind === 'examination' || this.formKind === 'operation';
    const needsDepartments = this.formKind === 'employee' || this.formKind === 'room';
    const needsPatients = this.formKind === 'examination' || this.formKind === 'operation';
    const needsRooms = this.formKind === 'examination' || this.formKind === 'operation';
    const needsExaminationTypes = this.formKind === 'examination';
    const needsOperations = this.formKind === 'examination';

    forkJoin({
      patients: needsPatients ? this.clinicService.getPatients().pipe(catchError(() => of([]))) : of([]),
      employees: needsEmployees ? this.clinicService.getEmployees().pipe(catchError(() => of([]))) : of([]),
      departments: needsDepartments ? this.clinicService.getDepartments().pipe(catchError(() => of([]))) : of([]),
      rooms: needsRooms ? this.clinicService.getRooms().pipe(catchError(() => of([]))) : of([]),
      examinationTypes: needsExaminationTypes ? this.clinicService.getExaminationTypes().pipe(catchError(() => of([]))) : of([]),
      operations: needsOperations ? this.clinicService.getOperations().pipe(catchError(() => of([]))) : of([])
    }).subscribe({
      next: ({ patients, employees, departments, rooms, examinationTypes, operations }) => {
        this.patients = patients;
        this.employees = employees;
        this.departments = departments;
        this.rooms = rooms;
        this.examinationTypes = examinationTypes;
        this.operations = operations;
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
      this.applyEmployeeValidators();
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
      this.syncOperationSelection();
      this.applyExaminationValidators();
    }

    if (this.formKind === 'operation') {
      this.form.patchValue({
        patientId: this.patients[0]?.id || null,
        roomId: this.hallOptions[0]?.id || null,
        doctorIds: this.operationDoctorOptions.slice(0, 2).map(employee => employee.id),
        nurseIds: this.operationNurseOptions.slice(0, 2).map(employee => employee.id)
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
      case 'operation':
        return this.clinicService.createOperation(this.normalizeOperationPayload());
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
      payload.operationId = null;
      payload.operationMessage = null;
      payload.asaClassification = null;
    } else {
      payload.examinationTypeId = null;
    }

    return payload;
  }

  private normalizeOperationPayload(): any {
    return {
      ...this.form.value,
      scheduledById: this.userService.currentUser?.worker?.id,
      advanceAmount: Number(this.form.value.advanceAmount)
    };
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
        operationId: null,
        operationMessage: '',
        asaClassification: 'ASA_I'
      }, { emitEvent: false });
    } else {
      this.form.patchValue({ examinationTypeId: null }, { emitEvent: false });
    }
  }

  private applyEmployeeValidators(): void {
    const isMedical = this.isMedicalEmployee();
    const isDoctor = this.isDoctorFlow();
    const isTechnician = this.isTechnicianFlow();

    this.setValidators('medicalStaffType', isMedical ? [Validators.required] : []);
    this.setValidators('nonMedicalStaffType', !isMedical ? [Validators.required] : []);
    this.setValidators('professionalTitle', isMedical ? [Validators.required, Validators.maxLength(120)] : []);
    this.setValidators('educationLevel', isMedical ? [Validators.required, Validators.maxLength(120)] : []);
    this.setValidators('departmentId', isMedical ? [Validators.required] : []);
    this.setValidators('specialization', isDoctor ? [Validators.required, Validators.maxLength(120)] : []);
    this.setValidators('subspecialization', isDoctor ? [Validators.maxLength(120)] : []);
    this.setValidators('profile', isTechnician ? [Validators.required, Validators.maxLength(120)] : []);
  }

  private applyExaminationValidators(): void {
    const generalExam = this.isGeneralExam();

    this.setValidators('examinationTypeId', generalExam ? [Validators.required] : []);
    this.setValidators('durationMinutes', generalExam ? [] : [Validators.required, Validators.min(15), Validators.max(720)]);
    this.setValidators('operationId', generalExam ? [] : [Validators.required]);
    this.setValidators('asaClassification', generalExam ? [] : [Validators.required]);
    this.setValidators('operationMessage', generalExam ? [] : [Validators.required, Validators.minLength(10), Validators.maxLength(500)]);
  }

  private setValidators(controlName: string, validators: ValidatorFn[]): void {
    const control = this.form.get(controlName);
    if (!control) {
      return;
    }

    control.setValidators(validators.length ? validators : null);
    control.updateValueAndValidity({ emitEvent: false });
  }

  private futureDateTimeValidator(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) {
        return null;
      }

      const selectedDate = new Date(control.value);
      if (Number.isNaN(selectedDate.getTime())) {
        return { futureDateTime: true };
      }

      return selectedDate.getTime() > Date.now() ? null : { futureDateTime: true };
    };
  }

  private redirectTab(): string {
    switch (this.formKind) {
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

  private successMessage(): string {
    return {
      patient: 'Pacijent je uspešno dodat.',
      employee: 'Radnik je uspešno dodat.',
      examination: 'Pregled je uspešno zakazan.',
      operation: 'Operacija je sačuvana i čeka potvrdu uslova.',
      department: 'Odeljenje je uspešno dodato.',
      room: 'Prostorija je uspešno dodata.',
      'examination-type': 'Vrsta pregleda je uspešno dodata.'
    }[this.formKind as FormKind];
  }

  private clearErrors(): void {
    this.fieldErrors = {};
  }

  private applyBackendErrors(error: any): void {
    const backendFieldErrors = error?.error?.fieldErrors;
    if (!backendFieldErrors || typeof backendFieldErrors !== 'object') {
      return;
    }

    this.fieldErrors = backendFieldErrors;
    Object.keys(backendFieldErrors).forEach(controlName => {
      this.form.get(controlName)?.markAsTouched();
    });
  }

  private flash(message: string, type: 'success' | 'error'): void {
    this.notice = message;
    this.noticeType = type;
  }

  private extractMessage(error: any, fallback: string): string {
    return error?.error?.message || error?.message || fallback;
  }

  private resolvePatternError(controlName: string): string {
    switch (controlName) {
      case 'jmbg':
        return 'JMBG mora imati tačno 13 cifara.';
      case 'phone':
        return 'Telefon može da sadrži cifre, razmake, crtice i opciono + na početku.';
      default:
        return 'Format unosa nije ispravan.';
    }
  }

  onMultiSelectChange(controlName: 'doctorIds' | 'nurseIds', event: Event): void {
    const select = event.target as HTMLSelectElement;
    const values = Array.from(select.selectedOptions).map(option => Number(option.value));
    this.form.get(controlName)?.setValue(values);
    this.form.get(controlName)?.markAsTouched();
  }

  toggleOperationMember(controlName: 'doctorIds' | 'nurseIds', memberId: number): void {
    const control = this.form.get(controlName);
    const currentValue: number[] = control?.value || [];
    const nextValue = currentValue.includes(memberId)
      ? currentValue.filter(id => id !== memberId)
      : [...currentValue, memberId];

    control?.setValue(nextValue);
    control?.markAsTouched();
    control?.markAsDirty();
  }

  isOperationMemberSelected(controlName: 'doctorIds' | 'nurseIds', memberId: number): boolean {
    const currentValue: number[] = this.form?.get(controlName)?.value || [];
    return currentValue.includes(memberId);
  }

  operationDoctorRoleLabel(doctor: any): string {
    const specialization = this.normalizeText(doctor?.specialization);
    const subspecialization = this.normalizeText(doctor?.subspecialization);

    if (specialization.includes('aneste')) {
      return 'Anesteziolog';
    }
    if (specialization.includes('otorino') || specialization.includes('orl')) {
      return 'ORL specijalista';
    }
    if (subspecialization) {
      return doctor.subspecialization;
    }
    if (doctor?.professionalTitle) {
      return doctor.professionalTitle;
    }
    return 'Lekar';
  }

  operationNurseRoleLabel(nurse: any): string {
    const profile = this.normalizeText(nurse?.profile);
    if (profile.includes('aneste')) {
      return 'Anestezičar';
    }
    if (profile.includes('instrument')) {
      return 'Instrumentarka';
    }
    if (nurse?.profile) {
      return nurse.profile;
    }
    return 'Medicinski tehničar';
  }

  operationMemberSubtitle(member: any): string {
    const email = member?.email || '';
    return email || 'ORL tim';
  }

  formatOperationOption(operation: any): string {
    return `#${operation.id} · ${operation.roomLabel} · ${this.formatDateTimeLocal(operation.scheduledAt)}`;
  }

  private syncOperationSelection(): void {
    const control = this.form.get('operationId');
    if (!control) {
      return;
    }

    const availableIds = this.preoperativeOperationOptions.map(operation => operation.id);
    if (availableIds.includes(control.value)) {
      return;
    }

    control.setValue(availableIds[0] ?? null, { emitEvent: false });
  }

  private formatDateTimeLocal(value: any): string {
    const date = this.toDate(value);
    if (!date) {
      return 'Nepoznat termin';
    }

    return new Intl.DateTimeFormat('sr-Latn-RS', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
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

  private normalizeText(value: string | null | undefined): string {
    return (value || '').toLowerCase();
  }

}
