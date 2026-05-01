import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService, UserService } from '../service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {
  form!: FormGroup;
  submitted = false;
  notification = '';

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    public userService: UserService,
    private router: Router
  ) {}

  ngOnInit(): void {
    if (this.userService.currentUser) {
      this.router.navigate(['/workspace']);
      return;
    }

    this.form = this.fb.group({
      username: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitted = true;
    this.notification = '';

    this.authService.login(this.form.value).subscribe({
      next: () => {
        this.userService.getMyInfo().subscribe({
          next: () => this.router.navigate(['/workspace']),
          error: () => {
            this.submitted = false;
            this.notification = 'Prijava je uspela, ali učitavanje korisnika nije.';
          }
        });
      },
      error: () => {
        this.submitted = false;
        this.notification = 'Pogrešno korisničko ime ili lozinka.';
      }
    });
  }
}
