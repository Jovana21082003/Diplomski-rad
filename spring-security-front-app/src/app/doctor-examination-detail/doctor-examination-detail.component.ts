import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ClinicService, UserService } from '../service';

@Component({
  selector: 'app-doctor-examination-detail',
  templateUrl: './doctor-examination-detail.component.html',
  styleUrls: ['./doctor-examination-detail.component.css']
})
export class DoctorExaminationDetailComponent implements OnInit {
  examination: any;
  patient: any;
  loading = true;
  saving = false;
  notice = '';
  noticeType: 'success' | 'error' = 'success';
  completionForm!: FormGroup;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private fb: FormBuilder,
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

  get isDoctor(): boolean {
    return this.userService.hasRole('ROLE_DOCTOR');
  }

  get canComplete(): boolean {
    return this.isDoctor
      && this.examination?.status === 'SCHEDULED'
      && this.examination?.doctorId === this.userService.currentUser?.worker?.id;
  }

  get previewReports(): any[] {
    return Array.isArray(this.patient?.reports) ? this.patient.reports.slice(0, 3) : [];
  }

  submitCompletion(): void {
    if (this.completionForm.invalid || !this.examination) {
      this.completionForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.notice = '';

    const payload = {
      ...this.completionForm.value,
      doctorId: this.userService.currentUser?.worker?.id
    };

    this.clinicService.completeExamination(this.examination.id, payload).subscribe({
      next: () => {
        this.saving = false;
        this.notice = 'Pregled je uspešno završen i izveštaj je dodat u karton.';
        this.noticeType = 'success';
        this.loadExamination(this.examination.id);
      },
      error: (error: any) => {
        this.saving = false;
        this.notice = this.extractMessage(error, 'Završavanje pregleda nije uspelo.');
        this.noticeType = 'error';
      }
    });
  }

  backToWorkspace(): void {
    this.router.navigate(['/workspace'], { queryParams: { tab: 'schedule' } });
  }

  formatDateTime(value: any): string {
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

  openPatientChart(): void {
    if (!this.patient?.id) {
      return;
    }

    this.router.navigate(['/workspace/patients', this.patient.id]);
  }

  private initializePage(): void {
    if (!this.isDoctor) {
      this.router.navigate(['/workspace']);
      return;
    }

    this.completionForm = this.fb.group({
      performedAt: ['', Validators.required],
      findingText: ['', Validators.required]
    });

    const examinationId = Number(this.route.snapshot.paramMap.get('id'));
    if (!examinationId) {
      this.router.navigate(['/workspace']);
      return;
    }

    this.loadExamination(examinationId);
  }

  private loadExamination(examinationId: number): void {
    this.loading = true;

    this.clinicService.getExamination(examinationId).subscribe({
      next: (examination: any) => {
        if (examination.doctorId !== this.userService.currentUser?.worker?.id) {
          this.router.navigate(['/workspace']);
          return;
        }

        this.examination = examination;
        this.prefillCompletionDate(examination);
        this.loadPatient(examination.patientId);
      },
      error: () => {
        this.loading = false;
        this.notice = 'Pregled nije pronađen.';
        this.noticeType = 'error';
      }
    });
  }

  private loadPatient(patientId: number): void {
    this.clinicService.getPatient(patientId).subscribe({
      next: (patient: any) => {
        this.patient = patient;
        this.loading = false;
      },
      error: (error: any) => {
        this.loading = false;
        this.notice = this.extractMessage(error, 'Karton pacijenta nije moguće učitati.');
        this.noticeType = 'error';
      }
    });
  }

  private prefillCompletionDate(examination: any): void {
    const source = examination.plannedEndAt || examination.scheduledAt;
    const date = this.toDate(source);
    if (!date) {
      return;
    }

    const localValue = `${date.getFullYear()}-${this.pad(date.getMonth() + 1)}-${this.pad(date.getDate())}T${this.pad(date.getHours())}:${this.pad(date.getMinutes())}`;
    this.completionForm.patchValue({ performedAt: localValue }, { emitEvent: false });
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

  private pad(value: number): string {
    return value.toString().padStart(2, '0');
  }

  private extractMessage(error: any, fallback: string): string {
    return error?.error?.message || error?.message || fallback;
  }
}
