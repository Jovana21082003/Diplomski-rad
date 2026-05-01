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

  getMyExaminations() {
    return this.apiService.get(`${this.config.examinations_url.replace('/examinations', '')}/patient-portal/examinations`);
  }

  getExamination(id: number) {
    return this.apiService.get(`${this.config.examinations_url}/${id}`);
  }

  createExamination(payload: any) {
    return this.apiService.post(this.config.examinations_url, JSON.stringify(payload));
  }

  completeExamination(id: number, payload: any) {
    return this.apiService.patch(`${this.config.examinations_url}/${id}/complete`, JSON.stringify(payload));
  }

  cancelExamination(id: number, payload: any = {}) {
    return this.apiService.patch(`${this.config.examinations_url}/${id}/cancel`, JSON.stringify(payload));
  }
}
