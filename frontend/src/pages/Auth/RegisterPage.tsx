/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * REGISTER PAGE - New User Registration
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 308.5: Form Handling, 316.2: Event Handling
 * 
 * This demonstrates:
 * 1. Multi-field form validation
 * 2. Password confirmation matching
 * 3. Real-time validation feedback
 * 4. Error handling patterns
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card } from '@/components/common';
import { useAuth, useToast } from '@/context';
import {
    validateEmail,
    validatePassword,
    validatePasswordMatch,
    validateRequired,
} from '@/utils';
import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import styles from './Auth.module.css';

interface FormData {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  confirmPassword: string;
}

interface FormErrors {
  firstName?: string;
  lastName?: string;
  email?: string;
  password?: string;
  confirmPassword?: string;
  general?: string;
}

function RegisterPage() {
  const navigate = useNavigate();
  const { register } = useAuth();
  const { showToast } = useToast();
  
  // Form state
  const [formData, setFormData] = useState<FormData>({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState<FormErrors>({});
  const [isSubmitting, setIsSubmitting] = useState(false);
  
  /**
   * Handle input changes.
   * Module 308.5: Controlled form pattern
   */
  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    
    // Clear error when user starts typing
    if (errors[name as keyof FormErrors]) {
      setErrors((prev) => ({ ...prev, [name]: undefined }));
    }
  };
  
  /**
   * Validate all form fields.
   */
  const validateForm = (): boolean => {
    const newErrors: FormErrors = {};
    
    // First Name
    const firstNameError = validateRequired(formData.firstName, 'First name');
    if (firstNameError) newErrors.firstName = firstNameError;
    
    // Last Name
    const lastNameError = validateRequired(formData.lastName, 'Last name');
    if (lastNameError) newErrors.lastName = lastNameError;
    
    // Email
    const emailError = validateRequired(formData.email, 'Email') || validateEmail(formData.email);
    if (emailError) newErrors.email = emailError;
    
    // Password
    const passwordError = validateRequired(formData.password, 'Password') || validatePassword(formData.password);
    if (passwordError) newErrors.password = passwordError;
    
    // Confirm Password
    const confirmError = validatePasswordMatch(formData.password, formData.confirmPassword);
    if (confirmError) newErrors.confirmPassword = confirmError;
    
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };
  
  /**
   * Handle form submission.
   */
  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    
    if (!validateForm()) return;
    
    setIsSubmitting(true);
    setErrors({});
    
    try {
      await register({
        firstName: formData.firstName,
        lastName: formData.lastName,
        email: formData.email,
        password: formData.password,
      });
      showToast('Account created successfully!', 'success');
      navigate('/rewards', { replace: true });
    } catch (error) {
      const message = error instanceof Error ? error.message : 'Registration failed';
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
          <h1 className={styles.title}>Create Account</h1>
          <p className={styles.subtitle}>
            Join EngageRewards and start earning points
          </p>
        </div>
        
        {/* Registration Form */}
        <Card className={styles.card}>
          <Card.Body>
            <form onSubmit={handleSubmit} className={styles.form}>
              {/* General Error */}
              {errors.general && (
                <div className={styles.errorBanner}>
                  {errors.general}
                </div>
              )}
              
              {/* Name Fields - Row */}
              <div className={styles.row}>
                <div className={styles.field}>
                  <label htmlFor="firstName" className={styles.label}>
                    First Name
                  </label>
                  <input
                    id="firstName"
                    name="firstName"
                    type="text"
                    value={formData.firstName}
                    onChange={handleChange}
                    className={`${styles.input} ${errors.firstName ? styles.inputError : ''}`}
                    placeholder="John"
                    autoComplete="given-name"
                    disabled={isSubmitting}
                  />
                  {errors.firstName && (
                    <span className={styles.errorText}>{errors.firstName}</span>
                  )}
                </div>
                
                <div className={styles.field}>
                  <label htmlFor="lastName" className={styles.label}>
                    Last Name
                  </label>
                  <input
                    id="lastName"
                    name="lastName"
                    type="text"
                    value={formData.lastName}
                    onChange={handleChange}
                    className={`${styles.input} ${errors.lastName ? styles.inputError : ''}`}
                    placeholder="Doe"
                    autoComplete="family-name"
                    disabled={isSubmitting}
                  />
                  {errors.lastName && (
                    <span className={styles.errorText}>{errors.lastName}</span>
                  )}
                </div>
              </div>
              
              {/* Email Field */}
              <div className={styles.field}>
                <label htmlFor="email" className={styles.label}>
                  Email Address
                </label>
                <input
                  id="email"
                  name="email"
                  type="email"
                  value={formData.email}
                  onChange={handleChange}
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
                  name="password"
                  type="password"
                  value={formData.password}
                  onChange={handleChange}
                  className={`${styles.input} ${errors.password ? styles.inputError : ''}`}
                  placeholder="••••••••"
                  autoComplete="new-password"
                  disabled={isSubmitting}
                />
                {errors.password && (
                  <span className={styles.errorText}>{errors.password}</span>
                )}
                <span className={styles.hint}>
                  At least 8 characters with uppercase, lowercase, and number
                </span>
              </div>
              
              {/* Confirm Password Field */}
              <div className={styles.field}>
                <label htmlFor="confirmPassword" className={styles.label}>
                  Confirm Password
                </label>
                <input
                  id="confirmPassword"
                  name="confirmPassword"
                  type="password"
                  value={formData.confirmPassword}
                  onChange={handleChange}
                  className={`${styles.input} ${errors.confirmPassword ? styles.inputError : ''}`}
                  placeholder="••••••••"
                  autoComplete="new-password"
                  disabled={isSubmitting}
                />
                {errors.confirmPassword && (
                  <span className={styles.errorText}>{errors.confirmPassword}</span>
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
                Create Account
              </Button>
            </form>
          </Card.Body>
        </Card>
        
        {/* Login Link */}
        <p className={styles.altAction}>
          Already have an account?{' '}
          <Link to="/login" className={styles.link}>
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}

export default RegisterPage;
