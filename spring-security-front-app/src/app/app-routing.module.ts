import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './home/home.component';
import { SignUpComponent } from './sign-up/sign-up.component';
import { WorkspaceComponent } from './workspace/workspace.component';
import { WorkspaceFormComponent } from './workspace-form/workspace-form.component';
import { DoctorExaminationDetailComponent } from './doctor-examination-detail/doctor-examination-detail.component';
import { DoctorPatientChartComponent } from './doctor-patient-chart/doctor-patient-chart.component';
import { DoctorOperationDetailComponent } from './doctor-operation-detail/doctor-operation-detail.component';

const routes: Routes = [
  {
    path: '',
    component: HomeComponent,
    pathMatch: 'full'
  },
  {
    path: 'login',
    component: HomeComponent,
  },
  {
    path: 'workspace',
    component: WorkspaceComponent,
  },
  {
    path: 'workspace/new/:kind',
    component: WorkspaceFormComponent,
  },
  {
    path: 'workspace/examinations/:id',
    component: DoctorExaminationDetailComponent,
  },
  {
    path: 'workspace/operations/:id',
    component: DoctorOperationDetailComponent,
  },
  {
    path: 'workspace/patients/:id',
    component: DoctorPatientChartComponent,
  },
  {
    path: 'signup',
    component: SignUpComponent,
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
