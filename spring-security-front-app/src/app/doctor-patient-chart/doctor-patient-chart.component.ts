import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ClinicService, UserService } from '../service';

@Component({
  selector: 'app-doctor-patient-chart',
  templateUrl: './doctor-patient-chart.component.html',
  styleUrls: ['./doctor-patient-chart.component.css']
})
export class DoctorPatientChartComponent implements OnInit {
  patient: any;
  loading = true;
  notice = '';
  noticeType: 'success' | 'error' = 'success';

  constructor(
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

  get isDoctor(): boolean {
    return this.userService.hasRole('ROLE_DOCTOR');
  }

  get patientFullName(): string {
    if (!this.patient) {
      return '';
    }

    return `${this.patient.firstName} ${this.patient.lastName}`;
  }

  backToPatients(): void {
    this.router.navigate(['/workspace'], { queryParams: { tab: 'patients' } });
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

  private initializePage(): void {
    if (!this.isDoctor) {
      this.router.navigate(['/workspace']);
      return;
    }

    const patientId = Number(this.route.snapshot.paramMap.get('id'));
    if (!patientId) {
      this.router.navigate(['/workspace']);
      return;
    }

    this.clinicService.getPatient(patientId).subscribe({
      next: (patient: any) => {
        this.patient = patient;
        this.loading = false;
      },
      error: (error: any) => {
        this.loading = false;
        this.notice = this.extractMessage(error, 'Elektronski karton nije moguće učitati.');
        this.noticeType = 'error';
      }
    });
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

  private extractMessage(error: any, fallback: string): string {
    return error?.error?.message || error?.message || fallback;
  }
}
