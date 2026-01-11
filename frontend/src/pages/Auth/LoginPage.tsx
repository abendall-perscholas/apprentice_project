/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * LOGIN PAGE - User Authentication
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.5: Interactive React Components
 * 
 * Related Lessons:
 * - 320H.5: Interactive React Components (form handling)
 * - 320H.3: useState for form state management
 * - 320H.8: React Router (navigation after login)
 * - 320H.10: useContext (useAuth hook)
 * - 308A.3: Async/await for login API call
 * 
 * This demonstrates:
 * 1. Controlled form inputs (React state)
 * 2. Form validation with real-time feedback
 * 3. Async form submission
 * 4. Error handling and user feedback
 * 5. Navigation after successful login
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card } from '@/components/common';
import { useAuth, useToast } from '@/context';
import { validateEmail, validateRequired } from '@/utils';
import { useState, type FormEvent } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import styles from './Auth.module.css';

interface FormErrors {
  email?: string;
  password?: string;
  general?: string;
}

function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const { login } = useAuth();
  const { showToast } = useToast();
  
  // Form state - Module 308.5: Controlled components
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errors, setErrors] = useState<FormErrors>({});
  const [isSubmitting, setIsSubmitting] = useState(false);
  
  // Get the intended destination (for redirect after login)
  const from = (location.state as { from?: Location })?.from?.pathname || '/rewards';
  
  /**
   * Validate form fields.
   * Returns true if valid, false otherwise.
   */
  const validateForm = (): boolean => {
    const newErrors: FormErrors = {};
    
    // Validate email
    const emailError = validateRequired(email, 'Email') || validateEmail(email);
    if (emailError) newErrors.email = emailError;
    
    // Validate password
    const passwordError = validateRequired(password, 'Password');
    if (passwordError) newErrors.password = passwordError;
    
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };
  
  /**
   * Handle form submission.
   * Module 316.2: Form event handling
   */
  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    
    if (!validateForm()) return;
    
    setIsSubmitting(true);
    setErrors({});
    
    try {
      await login({ email, password });
      showToast('Welcome back!', 'success');
      navigate(from, { replace: true });
    } catch (error) {
      const message = error instanceof Error ? error.message : 'Login failed';
      setErrors({ general: message });
      showToast(message, 'error');
    } finally {
      setIsSubmitting(false);
    }
  };
  
  return (
    <div className={styles.container}>
      <div className={styles.wrapper}>
        {/* Header */}
        <div className={styles.header}>
          <span className={styles.logo}>🎯</span>
          <h1 className={styles.title}>Welcome Back</h1>
          <p className={styles.subtitle}>
            Sign in to access your rewards
          </p>
        </div>
        
        {/* Login Form */}
        <Card className={styles.card}>
          <Card.Body>
            <form onSubmit={handleSubmit} className={styles.form}>
              {/* General Error */}
              {errors.general && (
                <div className={styles.errorBanner}>
                  {errors.general}
                </div>
              )}
              
              {/* Email Field */}
              <div className={styles.field}>
                <label htmlFor="email" className={styles.label}>
                  Email Address
                </label>
                <input
                  id="email"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className={`${styles.input} ${errors.email ? styles.inputError : ''}`}
                  placeholder="you@company.com"
                  autoComplete="email"
                  disabled={isSubmitting}
                />
                {errors.email && (
                  <span className={styles.errorText}>{errors.email}</span>
                )}
              </div>
              
              {/* Password Field */}
              <div className={styles.field}>
                <label htmlFor="password" className={styles.label}>
                  Password
                </label>
                <input
                  id="password"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className={`${styles.input} ${errors.password ? styles.inputError : ''}`}
                  placeholder="••••••••"
                  autoComplete="current-password"
                  disabled={isSubmitting}
                />
                {errors.password && (
                  <span className={styles.errorText}>{errors.password}</span>
                )}
              </div>
              
              {/* Submit Button */}
              <Button
                type="submit"
                variant="primary"
                size="lg"
                fullWidth
                isLoading={isSubmitting}
              >
                Sign In
              </Button>
            </form>
          </Card.Body>
        </Card>
        
        {/* Register Link */}
        <p className={styles.altAction}>
          Don&apos;t have an account?{' '}
          <Link to="/register" className={styles.link}>
            Create one
          </Link>
        </p>
        
        {/* Demo Credentials - Only shown in development */}
        {import.meta.env.DEV && (
          <Card className={styles.demoCard}>
            <Card.Body>
              <h3 className={styles.demoTitle}>Demo Accounts (Dev Only)</h3>
              <div className={styles.demoCredentials}>
                <div className={styles.demoAccount}>
                  <strong>Admin:</strong> admin@company.com / admin123
                </div>
                <div className={styles.demoAccount}>
                  <strong>Employee:</strong> john.doe@company.com / password123
                </div>
              </div>
            </Card.Body>
          </Card>
        )}
      </div>
    </div>
  );
}

export default LoginPage;
