import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { ApiService } from './services/api.service';
import { LoginComponent } from './components/login/login.component';
import { UserDashboardComponent } from './components/user-dashboard/user-dashboard.component';
import { AdminDashboardComponent } from './components/admin-dashboard/admin-dashboard.component';
import { User } from './models/data.models';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [AsyncPipe, LoginComponent, UserDashboardComponent, AdminDashboardComponent],
})
export class AppComponent {
  apiService = inject(ApiService);
  currentUser = this.apiService.currentUser;

  handleLogin(user: User) {
    this.apiService.currentUser.set(user);
  }

  handleLogout() {
    this.apiService.logout();
  }
}