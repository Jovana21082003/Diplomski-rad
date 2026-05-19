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
  semanticQuery = '';
  literatureResults: any[] = [];
  literatureSummary = '';
  literatureSummaryModel = '';
  searchingLiterature = false;
  literatureMessage = '';
  literatureMessageType: 'info' | 'error' = 'info';
  showDosageCalculator = false;
  dosageProducts: any[] = [];
  selectedDosageProduct: any = null;
  dosageAgeYears: number | null = null;
  dosageAdditionalMonths: number | null = null;
  dosageWeightKg: number | null = null;
  dosageLoading = false;
  dosageMessage = '';
  dosageMessageType: 'info' | 'error' = 'info';
  dosageResult: any = null;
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

  get literatureSources(): any[] {
    if (!Array.isArray(this.literatureResults)) {
      return [];
    }

    const seen = new Set<string>();
    return this.literatureResults.filter((result: any) => {
      const key = `${result?.title || ''}|${result?.fileName || ''}|${result?.publicationYear || ''}`;
      if (!key.trim() || seen.has(key)) {
        return false;
      }
      seen.add(key);
      return true;
    });
  }

  get isPreoperativeExamination(): boolean {
    return this.examination?.examinationKind === 'PREOPERATIVE';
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

  searchLiterature(): void {
    const query = this.semanticQuery.trim();
    if (!query) {
      this.literatureResults = [];
      this.literatureSummary = '';
      this.literatureSummaryModel = '';
      this.literatureMessage = 'Unesi pitanje, simptom, dijagnozu ili terapijsku dilemu za semantičku pretragu.';
      this.literatureMessageType = 'info';
      return;
    }

    this.searchingLiterature = true;
    this.literatureMessage = '';

    this.clinicService.searchLiterature(query).subscribe({
      next: (response: any) => {
        this.searchingLiterature = false;
        this.literatureResults = Array.isArray(response?.results) ? response.results : [];
        this.literatureSummary = typeof response?.summary === 'string' ? response.summary.trim() : '';
        this.literatureSummaryModel = typeof response?.summaryModel === 'string' ? response.summaryModel.trim() : '';
        this.literatureMessage = (this.literatureSummary || this.literatureResults.length)
          ? ''
          : 'Nema dovoljno sličnih delova radova za ovaj upit.';
        this.literatureMessageType = 'info';
      },
      error: (error: any) => {
        this.searchingLiterature = false;
        this.literatureResults = [];
        this.literatureSummary = '';
        this.literatureSummaryModel = '';
        this.literatureMessage = this.extractMessage(error, 'Semantička pretraga trenutno nije dostupna.');
        this.literatureMessageType = 'error';
      }
    });
  }

  toggleDosageCalculator(): void {
    this.showDosageCalculator = !this.showDosageCalculator;

    if (this.showDosageCalculator && !this.dosageProducts.length) {
      this.loadDosageProducts();
    }
  }

  calculateDosage(): void {
    if (!this.selectedDosageProduct?.productCode) {
      this.dosageResult = null;
      this.dosageMessage = 'Odaberi preparat za obračun.';
      this.dosageMessageType = 'error';
      return;
    }

    const totalMonths = (Number(this.dosageAgeYears) || 0) * 12 + (Number(this.dosageAdditionalMonths) || 0);
    const weightKg = Number(this.dosageWeightKg);

    if (totalMonths < 0) {
      this.dosageResult = null;
      this.dosageMessage = 'Uzrast nije ispravan.';
      this.dosageMessageType = 'error';
      return;
    }

    if (!weightKg || weightKg <= 0) {
      this.dosageResult = null;
      this.dosageMessage = 'Unesi težinu deteta u kilogramima.';
      this.dosageMessageType = 'error';
      return;
    }

    this.dosageLoading = true;
    this.dosageMessage = '';
    this.dosageResult = null;

    this.clinicService.calculatePediatricDosage({
      productCode: this.selectedDosageProduct.productCode,
      ageMonths: totalMonths,
      weightKg
    }).subscribe({
      next: (response: any) => {
        this.dosageLoading = false;
        this.dosageResult = response;
        this.dosageMessage = 'Demo obračun je spreman. Lekar mora potvrditi konačnu terapiju.';
        this.dosageMessageType = 'info';
      },
      error: (error: any) => {
        this.dosageLoading = false;
        this.dosageResult = null;
        this.dosageMessage = this.extractMessage(error, 'Obračun doze trenutno nije dostupan.');
        this.dosageMessageType = 'error';
      }
    });
  }

  insertDosageIntoReport(): void {
    if (!this.dosageResult) {
      return;
    }

    const result = this.dosageResult;
    const duration = this.formatDuration(result.durationMinDays, result.durationMaxDays);
    const practical = result.practicalAmountPerAdministration != null
      ? `${result.practicalAmountPerAdministration} ${result.practicalUnit}`
      : 'nije dostupno';
    const totalDaily = result.totalDailyPracticalAmount != null
      ? `${result.totalDailyPracticalAmount} ${result.practicalUnit}`
      : 'nije dostupno';

    const text = [
      `[Pedijatrijski demo kalkulator]`,
      `Preparat: ${result.displayName}`,
      `Pacijent: ${this.formatAge(result.patientAgeMonths)}, ${result.patientWeightKg} kg`,
      result.dosePerAdministrationMg != null ? `Doza po primeni: ${result.dosePerAdministrationMg} mg` : null,
      `Praktična količina po primeni: ${practical}`,
      `Učestalost: ${result.frequencyPerDay} puta dnevno`,
      duration ? `Trajanje: ${duration}` : null,
      `Ukupno dnevno: ${totalDaily}`
    ].filter(Boolean).join('\n');

    const control = this.completionForm.get('findingText');
    const currentValue = control?.value?.trim() || '';
    control?.setValue(currentValue ? `${currentValue}\n\n${text}` : text);
    control?.markAsDirty();
  }

  insertExcerptIntoReport(excerpt: string): void {
    if (!excerpt) {
      return;
    }

    const control = this.completionForm.get('findingText');
    const currentValue = control?.value?.trim() || '';
    const nextValue = currentValue
      ? `${currentValue}\n\n[Relevantan izvod iz literature]\n${excerpt}`
      : excerpt;
    control?.setValue(nextValue);
    control?.markAsDirty();
  }

  insertSummaryIntoReport(): void {
    if (!this.literatureSummary) {
      return;
    }

    const label = this.literatureSummaryModel
      ? `[Objedinjeni sažetak literature - ${this.literatureSummaryModel}]`
      : '[Objedinjeni sažetak literature]';
    const control = this.completionForm.get('findingText');
    const currentValue = control?.value?.trim() || '';
    const nextValue = currentValue
      ? `${currentValue}\n\n${label}\n${this.literatureSummary}`
      : `${label}\n${this.literatureSummary}`;
    control?.setValue(nextValue);
    control?.markAsDirty();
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
      findingText: ['', Validators.required],
      approvedForOperation: [null]
    });
    this.literatureMessage = 'Pretragom literature možeš brzo pronaći relevantne delove ORL radova dok pišeš izveštaj.';
    this.literatureMessageType = 'info';
    this.dosageMessage = 'Demo kalkulator služi za orijentacioni obračun terapije kod pedijatrijskih ORL pacijenata.';
    this.dosageMessageType = 'info';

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

    if (examination.examinationKind === 'PREOPERATIVE') {
      this.completionForm.get('approvedForOperation')?.setValidators([Validators.required]);
    } else {
      this.completionForm.get('approvedForOperation')?.clearValidators();
      this.completionForm.patchValue({ approvedForOperation: null }, { emitEvent: false });
    }
    this.completionForm.get('approvedForOperation')?.updateValueAndValidity({ emitEvent: false });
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

  private loadDosageProducts(): void {
    this.clinicService.getPediatricDosageProducts().subscribe({
      next: (products: any) => {
        this.dosageProducts = Array.isArray(products) ? products : [];
      },
      error: (error: any) => {
        this.dosageMessage = this.extractMessage(error, 'Lista preparata za kalkulator nije dostupna.');
        this.dosageMessageType = 'error';
      }
    });
  }

  formatAge(ageMonths: number | null): string {
    if (ageMonths == null) {
      return 'uzrast nije dostupan';
    }
    const years = Math.floor(ageMonths / 12);
    const months = ageMonths % 12;
    if (years > 0 && months > 0) {
      return `${years} god ${months} mes`;
    }
    if (years > 0) {
      return `${years} god`;
    }
    return `${months} mes`;
  }

  formatDuration(minDays: number | null, maxDays: number | null): string {
    if (minDays == null && maxDays == null) {
      return '';
    }
    if (minDays != null && maxDays != null && minDays !== maxDays) {
      return `${minDays}-${maxDays} dana`;
    }
    return `${minDays ?? maxDays} dana`;
  }
}
