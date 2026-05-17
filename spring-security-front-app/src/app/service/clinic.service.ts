import { Injectable } from '@angular/core';
import { ApiService } from './api.service';
import { ConfigService } from './config.service';

@Injectable({
  providedIn: 'root'
})
export class ClinicService {

  constructor(
    private apiService: ApiService,
    private config: ConfigService
  ) {}

  getPatients() {
    return this.apiService.get(this.config.patients_url);
  }

  getPatient(id: number) {
    return this.apiService.get(`${this.config.patients_url}/${id}`);
  }

  getMyMedicalRecord() {
    return this.apiService.get(`${this.config.patients_url.replace('/patients', '')}/patient-portal/medical-record`);
  }

  createPatient(payload: any) {
    return this.apiService.post(this.config.patients_url, JSON.stringify(payload));
  }

  getEmployees(params?: any) {
    return this.apiService.get(this.config.employees_url, params);
  }

  createEmployee(payload: any) {
    return this.apiService.post(this.config.employees_url, JSON.stringify(payload));
  }

  getDepartments() {
    return this.apiService.get(this.config.departments_url);
  }

  createDepartment(payload: any) {
    return this.apiService.post(this.config.departments_url, JSON.stringify(payload));
  }

  getRooms(params?: any) {
    return this.apiService.get(this.config.rooms_url, params);
  }

  createRoom(payload: any) {
    return this.apiService.post(this.config.rooms_url, JSON.stringify(payload));
  }

  getExaminationTypes() {
    return this.apiService.get(this.config.examination_types_url);
  }

  createExaminationType(payload: any) {
    return this.apiService.post(this.config.examination_types_url, JSON.stringify(payload));
  }

  getExaminations() {
    return this.apiService.get(this.config.examinations_url);
  }

  getOperations() {
    return this.apiService.get(this.config.operations_url);
  }

  getOperation(id: number) {
    return this.apiService.get(`${this.config.operations_url}/${id}`);
  }

  getMyExaminations() {
    return this.apiService.get(`${this.config.examinations_url.replace('/examinations', '')}/patient-portal/examinations`);
  }

  getExamination(id: number) {
    return this.apiService.get(`${this.config.examinations_url}/${id}`);
  }

  createExamination(payload: any) {
    return this.apiService.post(this.config.examinations_url, JSON.stringify(payload));
  }

  createOperation(payload: any) {
    return this.apiService.post(this.config.operations_url, JSON.stringify(payload));
  }

  confirmOperationAdvancePayment(id: number, payload: any) {
    return this.apiService.patch(`${this.config.operations_url}/${id}/advance-payment`, JSON.stringify(payload));
  }

  confirmOperation(id: number) {
    return this.apiService.post(`${this.config.operations_url}/${id}/confirm`, JSON.stringify({}));
  }

  cancelOperation(id: number, payload: any = {}) {
    return this.apiService.patch(`${this.config.operations_url}/${id}/cancel`, JSON.stringify(payload));
  }

  addOperationReport(id: number, payload: any) {
    return this.apiService.postBody(`${this.config.operations_url}/${id}/report`, JSON.stringify(payload));
  }

  completeExamination(id: number, payload: any) {
    return this.apiService.patch(`${this.config.examinations_url}/${id}/complete`, JSON.stringify(payload));
  }

  cancelExamination(id: number, payload: any = {}) {
    return this.apiService.patch(`${this.config.examinations_url}/${id}/cancel`, JSON.stringify(payload));
  }

  searchLiterature(query: string) {
    return this.apiService.postBody(`${this.config.literature_url}/search`, JSON.stringify({ query }));
  }

  reindexLiterature() {
    return this.apiService.postBody(`${this.config.literature_url}/reindex`, JSON.stringify({}));
  }

  getPediatricDosageProducts() {
    return this.apiService.get(this.config.pediatric_dosage_url + '/products');
  }

  calculatePediatricDosage(payload: any) {
    return this.apiService.postBody(`${this.config.pediatric_dosage_url}/calculate`, JSON.stringify(payload));
  }
}
