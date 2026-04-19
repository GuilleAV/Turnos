import { Component, ChangeDetectionStrategy, output, inject, signal } from '@angular/core';
import { ApiService } from '../../services/api.service';
import { User } from '../../models/data.models';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrl: './login.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginComponent {
  loginSuccess = output<User>();
  apiService = inject(ApiService);

  username = signal('');
  password = signal('');
  errorMessage = signal<string | null>(null);
  isLoading = signal(false);

  async handleLogin() {
    if (!this.username() || !this.password()) {
      this.errorMessage.set('Por favor, ingrese usuario y contraseña.');
      return;
    }
    
    this.isLoading.set(true);
    this.errorMessage.set(null);

    try {
      const user = await this.apiService.login(this.username(), this.password());
      if (user) {
        this.loginSuccess.emit(user);
      } else {
        this.errorMessage.set('Credenciales incorrectas o usuario deshabilitado.');
      }
    } catch (error) {
       this.errorMessage.set('Ocurrió un error al intentar iniciar sesión.');
    } finally {
      this.isLoading.set(false);
    }
  }
}