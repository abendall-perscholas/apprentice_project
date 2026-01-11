/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * MANAGE REWARDS PAGE - Admin Reward Management
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.5: Interactive React Components
 * 
 * Related Lessons:
 * - 320H.5: Form handling and interactive components
 * - 320H.3: useState for form and modal state
 * - 320H.7: useEffect for data fetching
 * - 308A.3: Async/await for CRUD operations
 * - 317.1: TypeScript interfaces
 * 
 * This page allows admins to:
 * 1. View all rewards
 * 2. Create new rewards
 * 3. Edit existing rewards
 * 4. Delete rewards
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card, Modal, PageLoading } from '@/components/common';
import { useToast } from '@/context';
import { rewardService } from '@/services';
import type { Reward } from '@/types';
import { formatPoints, validateRequired } from '@/utils';
import { useEffect, useState, type FormEvent } from 'react';
import styles from './ManageRewards.module.css';

interface RewardFormData {
  name: string;
  description: string;
  pointCost: number;
  quantity: number;
  category: string;
  imageUrl: string;
}

const emptyFormData: RewardFormData = {
  name: '',
  description: '',
  pointCost: 100,
  quantity: 10,
  category: '',
  imageUrl: '',
};

function ManageRewardsPage() {
  const { showToast } = useToast();
  
  const [rewards, setRewards] = useState<Reward[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  
  // Modal state
  const [showModal, setShowModal] = useState(false);
  const [editingReward, setEditingReward] = useState<Reward | null>(null);
  const [formData, setFormData] = useState<RewardFormData>(emptyFormData);
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [isSaving, setIsSaving] = useState(false);
  
  /**
   * Fetch rewards on mount.
   * 
   * INSTRUCTOR NOTE - Cleanup Pattern (Module 320: React Lifecycle)
   * The isMounted flag ensures we don't update state after unmount.
   */
  useEffect(() => {
    let isMounted = true;
    
    const loadRewards = async () => {
      try {
        setLoading(true);
        const data = await rewardService.getActiveRewards();
        if (isMounted) {
          setRewards(data);
        }
      } catch (err) {
        if (isMounted) {
          const message = err instanceof Error ? err.message : 'Failed to load rewards';
          setError(message);
          showToast(message, 'error');
        }
      } finally {
        if (isMounted) {
          setLoading(false);
        }
      }
    };
    
    loadRewards();
    
    return () => {
      isMounted = false;
    };
  }, [showToast]);
  
  /**
   * Refresh rewards list (called after create/update).
   */
  const fetchRewards = async () => {
    try {
      setLoading(true);
      const data = await rewardService.getActiveRewards();
      setRewards(data);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to load rewards';
      setError(message);
      showToast(message, 'error');
    } finally {
      setLoading(false);
    }
  };
  
  /**
   * Open modal for creating new reward.
   */
  const handleCreate = () => {
    setEditingReward(null);
    setFormData(emptyFormData);
    setFormErrors({});
    setShowModal(true);
  };
  
  /**
   * Open modal for editing existing reward.
   */
  const handleEdit = (reward: Reward) => {
    setEditingReward(reward);
    setFormData({
      name: reward.name,
      description: reward.description || '',
      pointCost: reward.pointCost,
      quantity: reward.quantity,
      category: reward.category || '',
      imageUrl: reward.imageUrl || '',
    });
    setFormErrors({});
    setShowModal(true);
  };
  
  /**
   * Handle form input changes.
   */
  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value, type } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: type === 'number' ? parseInt(value, 10) || 0 : value,
    }));
  };
  
  /**
   * Validate form.
   */
  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};
    
    const nameError = validateRequired(formData.name, 'Name');
    if (nameError) errors.name = nameError;
    
    if (formData.pointCost <= 0) {
      errors.pointCost = 'Points must be greater than 0';
    }
    
    if (formData.quantity < 0) {
      errors.quantity = 'Quantity cannot be negative';
    }
    
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };
  
  /**
   * Handle form submission.
   */
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) return;
    
    setIsSaving(true);
    try {
      if (editingReward) {
        await rewardService.updateReward(editingReward.id, formData);
        showToast('Reward updated successfully', 'success');
      } else {
        await rewardService.createReward(formData);
        showToast('Reward created successfully', 'success');
      }
      setShowModal(false);
      fetchRewards();
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to save reward';
      showToast(message, 'error');
    } finally {
      setIsSaving(false);
    }
  };
  
  if (loading) {
    return <PageLoading text="Loading rewards..." />;
  }
  
  if (error) {
    return (
      <div className={styles.container}>
        <div className={styles.error}>
          <h2>Unable to Load Rewards</h2>
          <p>{error}</p>
        </div>
      </div>
    );
  }
  
  return (
    <div className={styles.container}>
      <header className={styles.header}>
        <div>
          <h1 className={styles.title}>Manage Rewards</h1>
          <p className={styles.subtitle}>{rewards.length} rewards in catalog</p>
        </div>
        <Button variant="primary" onClick={handleCreate}>
          + Add Reward
        </Button>
      </header>
      
      {/* Rewards Table */}
      <Card>
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Name</th>
                <th>Category</th>
                <th>Points</th>
                <th>Stock</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {rewards.map((reward) => (
                <tr key={reward.id}>
                  <td>
                    <div className={styles.rewardCell}>
                      <div className={styles.rewardImage}>
                        {reward.imageUrl ? (
                          <img src={reward.imageUrl} alt={reward.name} />
                        ) : (
                          <span>🎁</span>
                        )}
                      </div>
                      <span className={styles.rewardName}>{reward.name}</span>
                    </div>
                  </td>
                  <td>{reward.category || '—'}</td>
                  <td>{formatPoints(reward.pointCost)}</td>
                  <td>
                    <span className={reward.quantity <= 5 ? styles.lowStock : ''}>
                      {reward.quantity}
                    </span>
                  </td>
                  <td>
                    <Button variant="ghost" size="sm" onClick={() => handleEdit(reward)}>
                      Edit
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Card>
      
      {/* Create/Edit Modal */}
      <Modal
        isOpen={showModal}
        onClose={() => setShowModal(false)}
        title={editingReward ? 'Edit Reward' : 'Create Reward'}
        size="lg"
      >
        <form onSubmit={handleSubmit} className={styles.form}>
          <div className={styles.formGrid}>
            <div className={styles.field}>
              <label htmlFor="name">Name *</label>
              <input
                id="name"
                name="name"
                type="text"
                value={formData.name}
                onChange={handleChange}
                className={formErrors.name ? styles.inputError : ''}
              />
              {formErrors.name && <span className={styles.error}>{formErrors.name}</span>}
            </div>
            
            <div className={styles.field}>
              <label htmlFor="category">Category</label>
              <input
                id="category"
                name="category"
                type="text"
                value={formData.category}
                onChange={handleChange}
                placeholder="e.g., Electronics, Gift Cards"
              />
            </div>
            
            <div className={styles.field}>
              <label htmlFor="pointCost">Points Required *</label>
              <input
                id="pointCost"
                name="pointCost"
                type="number"
                min="1"
                value={formData.pointCost}
                onChange={handleChange}
                className={formErrors.pointCost ? styles.inputError : ''}
              />
              {formErrors.pointCost && <span className={styles.error}>{formErrors.pointCost}</span>}
            </div>
            
            <div className={styles.field}>
              <label htmlFor="quantity">Quantity Available</label>
              <input
                id="quantity"
                name="quantity"
                type="number"
                min="0"
                value={formData.quantity}
                onChange={handleChange}
                className={formErrors.quantity ? styles.inputError : ''}
              />
              {formErrors.quantity && <span className={styles.error}>{formErrors.quantity}</span>}
            </div>
          </div>
          
          <div className={styles.field}>
            <label htmlFor="description">Description</label>
            <textarea
              id="description"
              name="description"
              rows={3}
              value={formData.description}
              onChange={handleChange}
            />
          </div>
          
          <div className={styles.field}>
            <label htmlFor="imageUrl">Image URL</label>
            <input
              id="imageUrl"
              name="imageUrl"
              type="url"
              value={formData.imageUrl}
              onChange={handleChange}
              placeholder="https://..."
            />
          </div>
          
          <div className={styles.formActions}>
            <Button type="button" variant="outline" onClick={() => setShowModal(false)}>
              Cancel
            </Button>
            <Button type="submit" variant="primary" isLoading={isSaving}>
              {editingReward ? 'Update Reward' : 'Create Reward'}
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default ManageRewardsPage;
