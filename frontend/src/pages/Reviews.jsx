import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { unwrap, getErrorMessage } from '../api/api';
import { useAuth } from '../context/AuthContext';
import Modal from '../components/Modal';
import Pagination from '../components/Pagination';
import LoadingSpinner from '../components/LoadingSpinner';
import Badge from '../components/Badge';

const REVIEW_SOURCES = [
  'GOOGLE_REVIEWS',
  'FACEBOOK',
  'WEBSITE',
  'TRUSTPILOT',
  'MANUAL_ENTRY',
];

function todayIso() {
  return new Date().toISOString().slice(0, 10);
}

function emptyForm(defaultBusinessId = '') {
  return {
    businessId: defaultBusinessId,
    customerName: '',
    customerEmail: '',
    rating: 5,
    reviewText: '',
    source: 'GOOGLE_REVIEWS',
    reviewDate: todayIso(),
  };
}

function StarRating({ rating }) {
  return (
    <span className="star-rating">
      {[1, 2, 3, 4, 5].map((s) => (
        <span key={s} className={s <= rating ? 'star star--filled' : 'star'}>★</span>
      ))}
    </span>
  );
}

export default function Reviews() {
  const { user } = useAuth();
  const [reviews, setReviews] = useState([]);
  const [businesses, setBusinesses] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [search, setSearch] = useState('');
  const [rating, setRating] = useState('');
  const [filterBusinessId, setFilterBusinessId] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState(emptyForm());
  const [saving, setSaving] = useState(false);

  const fetchBusinesses = async () => {
    try {
      const res = await api.get('/api/businesses', { params: { page: 0, size: 100 } });
      const data = unwrap(res);
      const list = data.content || [];
      setBusinesses(list);
      return list;
    } catch {
      return [];
    }
  };

  const fetchReviews = async () => {
    setLoading(true);
    try {
      const params = { page, size: 10, sort: ['reviewDate', 'desc'] };
      if (search) params.search = search;
      if (rating) params.rating = Number(rating);
      if (filterBusinessId) params.businessId = Number(filterBusinessId);
      const res = await api.get('/api/reviews', { params });
      const data = unwrap(res);
      setReviews(data.content);
      setTotalPages(data.totalPages);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBusinesses();
  }, []);

  useEffect(() => {
    fetchReviews();
  }, [page, rating, filterBusinessId]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchReviews();
  };

  const openCreate = async () => {
    setError('');
    setSuccess('');
    let list = businesses;
    if (list.length === 0) {
      list = await fetchBusinesses();
    }
    const defaultId = user?.businessId || list[0]?.id || '';
    setForm(emptyForm(defaultId ? String(defaultId) : ''));
    setModalOpen(true);
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      const payload = {
        businessId: Number(form.businessId),
        customerName: form.customerName.trim(),
        rating: Number(form.rating),
        reviewText: form.reviewText.trim(),
        source: form.source,
        reviewDate: form.reviewDate,
      };
      if (form.customerEmail.trim()) {
        payload.customerEmail = form.customerEmail.trim();
      }
      await api.post('/api/reviews', payload);
      setModalOpen(false);
      setSuccess('Review added successfully');
      setPage(0);
      fetchReviews();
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
          <h1 className="page-title">Reviews</h1>
          <p className="page-subtitle">Browse and manage customer reviews</p>
        </div>
        <button type="button" className="btn btn--primary" onClick={openCreate}>
          + Add Review
        </button>
      </div>

      <div className="card filters-card">
        <form onSubmit={handleSearch} className="filters">
          <div className="form-group">
            <input
              type="text"
              placeholder="Search reviews..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <div className="form-group">
            <select
              value={filterBusinessId}
              onChange={(e) => { setFilterBusinessId(e.target.value); setPage(0); }}
            >
              <option value="">All Businesses</option>
              {businesses.map((b) => (
                <option key={b.id} value={b.id}>{b.businessName}</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <select value={rating} onChange={(e) => { setRating(e.target.value); setPage(0); }}>
              <option value="">All Ratings</option>
              {[5, 4, 3, 2, 1].map((r) => (
                <option key={r} value={r}>{r} Stars</option>
              ))}
            </select>
          </div>
          <button type="submit" className="btn btn--primary">Search</button>
        </form>
      </div>

      {error && <div className="alert alert--error">{error}</div>}
      {success && <div className="alert alert--success">{success}</div>}

      <div className="card">
        {loading ? (
          <div className="page-loading"><LoadingSpinner /></div>
        ) : reviews.length === 0 ? (
          <p className="empty-state">No reviews found. Add your first review.</p>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Customer</th>
                  <th>Rating</th>
                  <th>Review</th>
                  <th>Source</th>
                  <th>Date</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {reviews.map((review) => (
                  <tr key={review.id}>
                    <td>{review.customerName}</td>
                    <td><StarRating rating={review.rating} /></td>
                    <td className="review-text-cell">
                      {review.reviewText?.length > 80
                        ? `${review.reviewText.slice(0, 80)}...`
                        : review.reviewText}
                    </td>
                    <td><Badge>{review.source?.replace('_', ' ')}</Badge></td>
                    <td>{review.reviewDate}</td>
                    <td>
                      <Link to={`/reviews/${review.id}`} className="btn btn--sm btn--ghost">
                        View
                      </Link>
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
        title="Add Review"
        size="lg"
      >
        <form onSubmit={handleSave} className="form-grid">
          <div className="form-group form-group--full">
            <label htmlFor="businessId">Business *</label>
            <select
              id="businessId"
              name="businessId"
              value={form.businessId}
              onChange={handleChange}
              required
            >
              <option value="">Select business</option>
              {businesses.map((b) => (
                <option key={b.id} value={b.id}>{b.businessName}</option>
              ))}
            </select>
            {businesses.length === 0 && (
              <p className="text-muted" style={{ fontSize: '0.875rem', marginTop: '0.25rem' }}>
                No business found. Create a business first.
              </p>
            )}
          </div>

          <div className="form-group">
            <label htmlFor="customerName">Customer Name *</label>
            <input
              id="customerName"
              name="customerName"
              value={form.customerName}
              onChange={handleChange}
              required
              maxLength={150}
            />
          </div>

          <div className="form-group">
            <label htmlFor="customerEmail">Customer Email</label>
            <input
              id="customerEmail"
              name="customerEmail"
              type="email"
              value={form.customerEmail}
              onChange={handleChange}
              maxLength={150}
            />
          </div>

          <div className="form-group">
            <label htmlFor="rating">Rating *</label>
            <select id="rating" name="rating" value={form.rating} onChange={handleChange} required>
              {[5, 4, 3, 2, 1].map((r) => (
                <option key={r} value={r}>{r} Stars</option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="source">Source *</label>
            <select id="source" name="source" value={form.source} onChange={handleChange} required>
              {REVIEW_SOURCES.map((s) => (
                <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="reviewDate">Review Date *</label>
            <input
              id="reviewDate"
              name="reviewDate"
              type="date"
              value={form.reviewDate}
              onChange={handleChange}
              required
              max={todayIso()}
            />
          </div>

          <div className="form-group form-group--full">
            <label htmlFor="reviewText">Review Text *</label>
            <textarea
              id="reviewText"
              name="reviewText"
              value={form.reviewText}
              onChange={handleChange}
              rows={4}
              required
              maxLength={5000}
              placeholder="What did the customer write?"
            />
          </div>

          <div className="form-actions form-group--full">
            <button type="button" className="btn btn--ghost" onClick={() => setModalOpen(false)}>
              Cancel
            </button>
            <button
              type="submit"
              className="btn btn--primary"
              disabled={saving || businesses.length === 0}
            >
              {saving ? 'Saving...' : 'Add Review'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
