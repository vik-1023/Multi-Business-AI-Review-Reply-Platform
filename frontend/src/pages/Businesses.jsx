import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { unwrap, getErrorMessage } from '../api/api';
import Modal from '../components/Modal';
import Pagination from '../components/Pagination';
import LoadingSpinner from '../components/LoadingSpinner';
import Badge from '../components/Badge';

const INDUSTRY_TYPES = [
  'RESTAURANT', 'HOTEL', 'CLINIC', 'SALON', 'E_COMMERCE', 'EDUCATION', 'REAL_ESTATE', 'CUSTOM',
];

const BRAND_TONES = ['FRIENDLY', 'PROFESSIONAL', 'LUXURY', 'CASUAL', 'FORMAL'];

const EMPTY_FORM = {
  businessName: '',
  industryType: 'RESTAURANT',
  website: '',
  email: '',
  phoneNumber: '',
  address: '',
  country: '',
  language: 'en',
  brandTone: 'PROFESSIONAL',
  aiInstructions: '',
  autoReplyEnabled: false,
};

export default function Businesses() {
  const [businesses, setBusinesses] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [deletingBiz, setDeletingBiz] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  const fetchBusinesses = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/businesses', { params: { page, size: 10 } });
      const data = unwrap(res);
      setBusinesses(data.content);
      setTotalPages(data.totalPages);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBusinesses();
  }, [page]);

  const openCreate = () => {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setModalOpen(true);
  };

  const openEdit = (biz) => {
    setEditingId(biz.id);
    setForm({
      businessName: biz.businessName || '',
      industryType: biz.industryType || 'RESTAURANT',
      website: biz.website || '',
      email: biz.email || '',
      phoneNumber: biz.phoneNumber || '',
      address: biz.address || '',
      country: biz.country || '',
      language: biz.language || 'en',
      brandTone: biz.brandTone || 'PROFESSIONAL',
      aiInstructions: biz.aiInstructions || '',
      autoReplyEnabled: biz.autoReplyEnabled || false,
    });
    setModalOpen(true);
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({ ...prev, [name]: type === 'checkbox' ? checked : value }));
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      if (editingId) {
        await api.put(`/api/businesses/${editingId}`, form);
      } else {
        await api.post('/api/businesses', form);
      }
      setModalOpen(false);
      fetchBusinesses();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deletingBiz) return;
    setSaving(true);
    try {
      await api.delete(`/api/businesses/${deletingBiz.id}`);
      setDeleteModalOpen(false);
      setDeletingBiz(null);
      fetchBusinesses();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Businesses</h1>
          <p className="page-subtitle">Manage your business profiles</p>
        </div>
        <button className="btn btn--primary" onClick={openCreate}>
          + Add Business
        </button>
      </div>

      {error && <div className="alert alert--error">{error}</div>}

      <div className="card">
        {loading ? (
          <div className="page-loading"><LoadingSpinner /></div>
        ) : businesses.length === 0 ? (
          <p className="empty-state">No businesses found. Create your first business.</p>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Industry</th>
                  <th>Email</th>
                  <th>Auto Reply</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {businesses.map((biz) => (
                  <tr key={biz.id}>
                    <td>
                      <Link to={`/businesses/${biz.id}`} className="link">
                        {biz.businessName}
                      </Link>
                    </td>
                    <td><Badge>{biz.industryType?.replace('_', ' ')}</Badge></td>
                    <td>{biz.email || '—'}</td>
                    <td>
                      <Badge variant={biz.autoReplyEnabled ? 'success' : 'default'}>
                        {biz.autoReplyEnabled ? 'On' : 'Off'}
                      </Badge>
                    </td>
                    <td className="actions-cell">
                      <button className="btn btn--sm btn--ghost" onClick={() => openEdit(biz)}>
                        Edit
                      </button>
                      <button
                        className="btn btn--sm btn--danger"
                        onClick={() => { setDeletingBiz(biz); setDeleteModalOpen(true); }}
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
      </div>

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editingId ? 'Edit Business' : 'Create Business'}
        size="lg"
      >
        <form onSubmit={handleSave} className="form-grid">
          <div className="form-group form-group--full">
            <label>Business Name *</label>
            <input name="businessName" value={form.businessName} onChange={handleChange} required />
          </div>
          <div className="form-group">
            <label>Industry *</label>
            <select name="industryType" value={form.industryType} onChange={handleChange}>
              {INDUSTRY_TYPES.map((t) => (
                <option key={t} value={t}>{t.replace('_', ' ')}</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Brand Tone</label>
            <select name="brandTone" value={form.brandTone} onChange={handleChange}>
              {BRAND_TONES.map((t) => (
                <option key={t} value={t}>{t}</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Email</label>
            <input name="email" type="email" value={form.email} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label>Phone</label>
            <input name="phoneNumber" value={form.phoneNumber} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label>Website</label>
            <input name="website" value={form.website} onChange={handleChange} />
          </div>
          <div className="form-group">
            <label>Country</label>
            <input name="country" value={form.country} onChange={handleChange} />
          </div>
          <div className="form-group form-group--full">
            <label>Address</label>
            <input name="address" value={form.address} onChange={handleChange} />
          </div>
          <div className="form-group form-group--full">
            <label>AI Instructions</label>
            <textarea name="aiInstructions" value={form.aiInstructions} onChange={handleChange} rows={3} />
          </div>
          <div className="form-group form-group--full">
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="autoReplyEnabled"
                checked={form.autoReplyEnabled}
                onChange={handleChange}
              />
              Enable Auto Reply
            </label>
          </div>
          <div className="form-actions form-group--full">
            <button type="button" className="btn btn--ghost" onClick={() => setModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn--primary" disabled={saving}>
              {saving ? 'Saving...' : editingId ? 'Update' : 'Create'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        isOpen={deleteModalOpen}
        onClose={() => setDeleteModalOpen(false)}
        title="Delete Business"
      >
        <p>Are you sure you want to delete <strong>{deletingBiz?.businessName}</strong>? This action cannot be undone.</p>
        <div className="form-actions">
          <button className="btn btn--ghost" onClick={() => setDeleteModalOpen(false)}>Cancel</button>
          <button className="btn btn--danger" onClick={handleDelete} disabled={saving}>
            {saving ? 'Deleting...' : 'Delete'}
          </button>
        </div>
      </Modal>
    </div>
  );
}
