/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * HOME PAGE - Landing Page for the Application
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.1: Introduction to React
 * 
 * Related Lessons:
 * - 320H.1: Introduction to React (JSX, component structure)
 * - 320H.2: State and Props (conditional rendering)
 * - 320H.8: React Router (Link component navigation)
 * - 307.1: Semantic HTML (section, article elements)
 * 
 * The home page provides:
 * 1. Hero section with CTA
 * 2. Feature highlights
 * 3. Quick navigation
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card } from '@/components/common';
import { useAuth } from '@/context';
import { Link } from 'react-router-dom';
import styles from './HomePage.module.css';

const features = [
  {
    icon: '🎯',
    title: 'Earn Points',
    description: 'Get recognized for your achievements and earn points for your contributions.',
  },
  {
    icon: '🎁',
    title: 'Redeem Rewards',
    description: 'Choose from a variety of rewards including gift cards, merchandise, and experiences.',
  },
  {
    icon: '🏆',
    title: 'Stay Motivated',
    description: 'Track your progress and stay motivated to achieve more every day.',
  },
];

function HomePage() {
  const { isAuthenticated, user } = useAuth();
  
  return (
    <div className={styles.page}>
      {/* Hero Section */}
      <section className={styles.hero}>
        <div className={styles.heroContent}>
          <h1 className={styles.heroTitle}>
            Welcome to <span className={styles.brand}>EngageRewards</span>
          </h1>
          <p className={styles.heroSubtitle}>
            Recognize excellence, celebrate achievements, and reward your team
          </p>
          
          {isAuthenticated ? (
            <div className={styles.heroActions}>
              <p className={styles.welcomeBack}>
                Welcome back, {user?.firstName}! 💎 You have{' '}
                <strong>{user?.pointsBalance.toLocaleString()}</strong> points.
              </p>
              <Link to="/rewards">
                <Button variant="primary" size="lg">
                  Browse Rewards
                </Button>
              </Link>
            </div>
          ) : (
            <div className={styles.heroActions}>
              <Link to="/register">
                <Button variant="primary" size="lg">
                  Get Started
                </Button>
              </Link>
              <Link to="/login">
                <Button variant="outline" size="lg">
                  Sign In
                </Button>
              </Link>
            </div>
          )}
        </div>
      </section>
      
      {/* Features Section */}
      <section className={styles.features}>
        <div className={styles.featuresContainer}>
          <h2 className={styles.sectionTitle}>How It Works</h2>
          <div className={styles.featuresGrid}>
            {features.map((feature) => (
              <Card key={feature.title} className={styles.featureCard}>
                <Card.Body>
                  <span className={styles.featureIcon}>{feature.icon}</span>
                  <h3 className={styles.featureTitle}>{feature.title}</h3>
                  <p className={styles.featureDescription}>{feature.description}</p>
                </Card.Body>
              </Card>
            ))}
          </div>
        </div>
      </section>
      
      {/* CTA Section */}
      <section className={styles.cta}>
        <div className={styles.ctaContainer}>
          <h2 className={styles.ctaTitle}>Ready to get started?</h2>
          <p className={styles.ctaText}>
            Join thousands of employees already earning and redeeming rewards.
          </p>
          {!isAuthenticated && (
            <Link to="/register">
              <Button variant="primary" size="lg">
                Create Your Account
              </Button>
            </Link>
          )}
        </div>
      </section>
    </div>
  );
}

export default HomePage;
