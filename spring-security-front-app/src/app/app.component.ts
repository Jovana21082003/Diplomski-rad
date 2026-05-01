import { Component, OnInit } from '@angular/core';
import { AuthService, UserService } from './service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  title = 'spring-security-front-app';

  constructor(
    private authService: AuthService,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    if (this.authService.isLoggedIn()) {
      this.userService.getMyInfo().subscribe({
        error: () => this.authService.logout()
      });
    }
  }
}
