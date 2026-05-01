import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ClinicService, UserService } from '../service';

@Component({
  selector: 'app-workspace',
  templateUrl: './workspace.component.html',
  styleUrls: ['./workspace.component.css']
})
export class WorkspaceComponent implements OnInit {
  patients: any[] = [];
  employees: any[] = [];
  departments: any[] = [];
  rooms: any[] = [];
  examinationTypes: any[] = [];
  examinations: any[] = [];

  patientForm!: FormGroup;
  employeeForm!: FormGroup;
  examinationTypeForm!: FormGroup;
  departmentForm!: FormGroup;
  roomForm!: FormGroup;
  examinationForm!: FormGroup;

  loading = false;
  savingPatient = false;
  savingEmployee = false;
  savingExamination = false;
  savingCatalog = false;
  activeTabIndex = 0;
  notice = '';
  noticeType: 'success' | 'error' = 'success';

  constructor(
    private fb: FormBuilder,
    private clinicService: ClinicService,
    public userService: UserService
  ) {}

  ngOnInit(): void {
    this.buildForms();
    this.loadWorkspace();
    this.employeeForm.get('employeeCategory')?.valueChanges.subscribe(() => this.resetEmployeeSpecificFields());
    this.employeeForm.get('medicalStaffType')?.valueChanges.subscribe(() => this.resetEmployeeSpecificFields());
    this.examinationForm.get('examinationKind')?.valueChanges.subscribe(() => this.resetExaminationSpecificFields());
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

  get doctorOptions(): any[] {
    return this.employees.filter(employee => employee.medicalStaffType === 'DOCTOR');
  }

  get nurseOptions(): any[] {
    return this.employees.filter(employee => employee.medicalStaffType === 'MEDICAL_TECHNICIAN');
  }

  get ordinationOptions(): any[] {
    return this.rooms.filter(room => room.roomType === 'ORDINATION');
  }

  private buildForms(): void {
    this.patientForm = this.fb.group({
      jmbg: ['', [Validators.required, Validators.minLength(13), Validators.maxLength(13)]],
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      email: [''],
      phone: [''],
      gender: ['FEMALE', Validators.required]
    });

    this.employeeForm = this.fb.group({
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

    this.examinationTypeForm = this.fb.group({
      name: ['', Validators.required],
      description: [''],
      durationMinutes: [30, [Validators.required, Validators.min(1)]]
    });

    this.departmentForm = this.fb.group({
      name: ['', Validators.required],
      location: ['']
    });

    this.roomForm = this.fb.group({
      label: ['', Validators.required],
      roomType: ['ORDINATION', Validators.required],
      departmentId: [1, Validators.required]
    });

    this.examinationForm = this.fb.group({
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
  }

  private loadWorkspace(): void {
    this.loading = true;
    this.notice = '';

    this.clinicService.getPatients().subscribe({
      next: (patients) => this.patients = patients,
      error: () => this.patients = []
    });

    this.clinicService.getEmployees().subscribe({
      next: (employees) => {
        this.employees = employees;
        if (!this.employeeForm.get('supervisorId')?.value && employees.length) {
          this.employeeForm.patchValue({ supervisorId: employees[0].id });
        }
      },
      error: () => this.employees = []
    });

    this.clinicService.getDepartments().subscribe({
      next: (departments) => {
        this.departments = departments;
        if (departments.length) {
          this.roomForm.patchValue({ departmentId: departments[0].id });
          this.employeeForm.patchValue({ departmentId: departments[0].id });
        }
      },
      error: () => this.departments = []
    });

    this.clinicService.getRooms().subscribe({
      next: (rooms) => this.rooms = rooms,
      error: () => this.rooms = []
    });

    this.clinicService.getExaminationTypes().subscribe({
      next: (types) => {
        this.examinationTypes = types;
        if (types.length) {
          this.examinationForm.patchValue({ examinationTypeId: types[0].id });
        }
      },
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

  submitPatient(): void {
    if (this.patientForm.invalid) {
      this.patientForm.markAllAsTouched();
      return;
    }

    this.savingPatient = true;
    this.clinicService.createPatient(this.patientForm.value).subscribe({
      next: () => {
        this.savingPatient = false;
        this.patientForm.reset({ gender: 'FEMALE' });
        this.flash('Pacijent je uspešno dodat.', 'success');
        this.loadWorkspace();
      },
      error: (error) => {
        this.savingPatient = false;
        this.flash(this.extractMessage(error, 'Dodavanje pacijenta nije uspelo.'), 'error');
      }
    });
  }

  submitEmployee(): void {
    if (this.employeeForm.invalid) {
      this.employeeForm.markAllAsTouched();
      return;
    }

    const payload = { ...this.employeeForm.value };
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

    this.savingEmployee = true;
    this.clinicService.createEmployee(payload).subscribe({
      next: () => {
        this.savingEmployee = false;
        this.employeeForm.reset({
          password: '123',
          employeeCategory: 'MEDICAL',
          medicalStaffType: 'DOCTOR',
          nonMedicalStaffType: 'ADMINISTRATIVE_WORKER',
          departmentId: this.departments[0]?.id || 1,
          supervisorId: this.employees[0]?.id || null
        });
        this.flash('Radnik je uspešno dodat.', 'success');
        this.loadWorkspace();
      },
      error: (error) => {
        this.savingEmployee = false;
        this.flash(this.extractMessage(error, 'Dodavanje radnika nije uspelo.'), 'error');
      }
    });
  }

  submitExaminationType(): void {
    if (this.examinationTypeForm.invalid) {
      this.examinationTypeForm.markAllAsTouched();
      return;
    }

    this.savingCatalog = true;
    this.clinicService.createExaminationType(this.examinationTypeForm.value).subscribe({
      next: () => {
        this.savingCatalog = false;
        this.examinationTypeForm.reset({ durationMinutes: 30 });
        this.flash('Vrsta pregleda je dodata.', 'success');
        this.loadWorkspace();
      },
      error: (error) => {
        this.savingCatalog = false;
        this.flash(this.extractMessage(error, 'Dodavanje vrste pregleda nije uspelo.'), 'error');
      }
    });
  }

  submitDepartment(): void {
    if (this.departmentForm.invalid) {
      this.departmentForm.markAllAsTouched();
      return;
    }

    this.savingCatalog = true;
    this.clinicService.createDepartment(this.departmentForm.value).subscribe({
      next: () => {
        this.savingCatalog = false;
        this.departmentForm.reset();
        this.flash('Odeljenje je dodato.', 'success');
        this.loadWorkspace();
      },
      error: (error) => {
        this.savingCatalog = false;
        this.flash(this.extractMessage(error, 'Dodavanje odeljenja nije uspelo.'), 'error');
      }
    });
  }

  submitRoom(): void {
    if (this.roomForm.invalid) {
      this.roomForm.markAllAsTouched();
      return;
    }

    this.savingCatalog = true;
    this.clinicService.createRoom(this.roomForm.value).subscribe({
      next: () => {
        this.savingCatalog = false;
        this.roomForm.reset({ roomType: 'ORDINATION', departmentId: this.departments[0]?.id || 1 });
        this.flash('Prostorija je dodata.', 'success');
        this.loadWorkspace();
      },
      error: (error) => {
        this.savingCatalog = false;
        this.flash(this.extractMessage(error, 'Dodavanje prostorije nije uspelo.'), 'error');
      }
    });
  }

  submitExamination(): void {
    if (this.examinationForm.invalid) {
      this.examinationForm.markAllAsTouched();
      return;
    }

    const payload = {
      ...this.examinationForm.value,
      scheduledById: this.currentUser?.worker?.id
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

    this.savingExamination = true;
    this.clinicService.createExamination(payload).subscribe({
      next: () => {
        this.savingExamination = false;
        this.examinationForm.reset({
          examinationKind: 'GENERAL',
          roomId: this.ordinationOptions[0]?.id || 1,
          durationMinutes: 45,
          asaClassification: 'ASA_I'
        });
        this.flash('Pregled je uspešno zakazan.', 'success');
        this.loadWorkspace();
      },
      error: (error) => {
        this.savingExamination = false;
        this.flash(this.extractMessage(error, 'Zakazivanje pregleda nije uspelo.'), 'error');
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

  isDoctorFlow(): boolean {
    return this.employeeForm.get('employeeCategory')?.value === 'MEDICAL'
      && this.employeeForm.get('medicalStaffType')?.value === 'DOCTOR';
  }

  isTechnicianFlow(): boolean {
    return this.employeeForm.get('employeeCategory')?.value === 'MEDICAL'
      && this.employeeForm.get('medicalStaffType')?.value === 'MEDICAL_TECHNICIAN';
  }

  isMedicalEmployee(): boolean {
    return this.employeeForm.get('employeeCategory')?.value === 'MEDICAL';
  }

  isGeneralExam(): boolean {
    return this.examinationForm.get('examinationKind')?.value === 'GENERAL';
  }

  roleNames(user: any): string[] {
    return user?.roles?.map((role: any) => role.name.replace('ROLE_', '').replaceAll('_', ' ')) || [];
  }

  private resetEmployeeSpecificFields(): void {
    if (this.employeeForm.get('employeeCategory')?.value === 'NON_MEDICAL') {
      this.employeeForm.patchValue({
        professionalTitle: '',
        educationLevel: '',
        departmentId: null,
        specialization: '',
        subspecialization: '',
        profile: ''
      }, { emitEvent: false });
    } else if (this.employeeForm.get('medicalStaffType')?.value === 'DOCTOR') {
      this.employeeForm.patchValue({ profile: '' }, { emitEvent: false });
    } else {
      this.employeeForm.patchValue({ specialization: '', subspecialization: '' }, { emitEvent: false });
    }
  }

  private resetExaminationSpecificFields(): void {
    if (this.isGeneralExam()) {
      this.examinationForm.patchValue({
        durationMinutes: 45,
        operationMessage: '',
        asaClassification: 'ASA_I'
      }, { emitEvent: false });
    } else {
      this.examinationForm.patchValue({
        examinationTypeId: null
      }, { emitEvent: false });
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
