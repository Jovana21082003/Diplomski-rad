import { Component, OnInit } from '@angular/core';
import { AuthService } from '../service';
import {UserService} from '../service/user.service';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit {

  constructor( private userService: UserService, private authService: AuthService) { }

  ngOnInit() {
  }

  hasSignedIn() {
    return !!this.userService.currentUser;
  }

  userName() {
    const user = this.userService.currentUser;
    if (user?.worker) {
      return user.worker.firstName + ' ' + user.worker.lastName;
    }
    if (user?.patient) {
      return user.patient.firstName + ' ' + user.patient.lastName;
    }
    return user?.username || '';
  }

  roleNames() {
    const user = this.userService.currentUser;
    return user?.roles?.map((role: any) => role.name.replace('ROLE_', '').replace(/_/g, ' ')) || [];
  }

  logout() {
    this.authService.logout();
  }
}
