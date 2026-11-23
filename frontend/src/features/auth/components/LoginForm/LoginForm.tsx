import { useState, type FormEvent } from 'react';
import { Alert } from '@/components/Alert/Alert';

interface LoginFormProps {
  onSubmit: (email: string, password: string) => void;
  isLoading: boolean;
  errorMessage: string | null;
}

export const LoginForm = ({ onSubmit, isLoading, errorMessage }: LoginFormProps) => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit(email, password);
  };

  return (
    <form className="form" onSubmit={handleSubmit}>
      <label className="field">
        Correo electrónico
        <input
          className="input"
          type="email"
          name="email"
          autoComplete="email"
          required
          value={email}
          onChange={(event) => setEmail(event.target.value)}
        />
      </label>
      <label className="field">
        Contraseña
        <input
          className="input"
          type="password"
          name="password"
          autoComplete="current-password"
          required
          value={password}
          onChange={(event) => setPassword(event.target.value)}
        />
      </label>
      {errorMessage !== null && (
        <Alert tone="error">{errorMessage}</Alert>
      )}
      <button className="btn btn-primary btn-block" type="submit" disabled={isLoading}>
        {isLoading ? 'Ingresando...' : 'Iniciar sesión'}
      </button>
    </form>
  );
};
