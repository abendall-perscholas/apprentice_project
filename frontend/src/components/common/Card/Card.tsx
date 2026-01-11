/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * CARD COMPONENT - Container with Shadow and Border
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.4: Thinking in React
 * 
 * Related Lessons:
 * - 320H.4: Component composition (Card.Header, Card.Body, Card.Footer)
 * - 320H.2: Props interface design
 * - 317.1: TypeScript interfaces
 * 
 * Cards are content containers that group related information.
 * This component uses the composition pattern with subcomponents.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { classNames } from '@/utils';
import type { HTMLAttributes, ReactNode } from 'react';
import styles from './Card.module.css';

// ════════════════════════════════════════════════════════════════════════════════
// TYPES
// ════════════════════════════════════════════════════════════════════════════════

export interface CardProps extends HTMLAttributes<HTMLDivElement> {
  /** Add hover effect */
  hoverable?: boolean;
  /** Remove padding */
  noPadding?: boolean;
  children: ReactNode;
}

export interface CardHeaderProps extends HTMLAttributes<HTMLDivElement> {
  children: ReactNode;
}

export interface CardBodyProps extends HTMLAttributes<HTMLDivElement> {
  children: ReactNode;
}

export interface CardFooterProps extends HTMLAttributes<HTMLDivElement> {
  children: ReactNode;
}

// ════════════════════════════════════════════════════════════════════════════════
// COMPONENTS
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Card - Main container component
 */
function Card({ 
  hoverable = false, 
  noPadding = false,
  className, 
  children, 
  ...props 
}: CardProps) {
  return (
    <div 
      className={classNames(
        styles.card,
        hoverable && styles.hoverable,
        noPadding && styles.noPadding,
        className
      )}
      {...props}
    >
      {children}
    </div>
  );
}

/**
 * Card.Header - Optional header section
 */
function CardHeader({ className, children, ...props }: CardHeaderProps) {
  return (
    <div className={classNames(styles.header, className)} {...props}>
      {children}
    </div>
  );
}

/**
 * Card.Body - Main content area
 */
function CardBody({ className, children, ...props }: CardBodyProps) {
  return (
    <div className={classNames(styles.body, className)} {...props}>
      {children}
    </div>
  );
}

/**
 * Card.Footer - Optional footer section
 */
function CardFooter({ className, children, ...props }: CardFooterProps) {
  return (
    <div className={classNames(styles.footer, className)} {...props}>
      {children}
    </div>
  );
}

// Attach subcomponents to Card
Card.Header = CardHeader;
Card.Body = CardBody;
Card.Footer = CardFooter;

export default Card;
