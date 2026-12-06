import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  protected readonly auth = inject(AuthService);

  protected email = '';
  protected password = '';

  protected enviar(): void {
    this.auth.iniciarSesion({ email: this.email.trim(), password: this.password });
  }
}
