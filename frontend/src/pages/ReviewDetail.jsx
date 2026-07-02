import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import api, { unwrap, getErrorMessage } from '../api/api';
import LoadingSpinner from '../components/LoadingSpinner';
import Badge from '../components/Badge';

function StarRating({ rating }) {
  return (
    <span className="star-rating star-rating--lg">
      {[1, 2, 3, 4, 5].map((s) => (
        <span key={s} className={s <= rating ? 'star star--filled' : 'star'}>★</span>
      ))}
    </span>
  );
}

export default function ReviewDetail() {
  const { id } = useParams();
  const [review, setReview] = useState(null);
  const [replies, setReplies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const [reviewRes, repliesRes] = await Promise.all([
          api.get(`/api/reviews/${id}`),
          api.get('/api/replies/history', { params: { reviewId: id, page: 0, size: 20 } }),
        ]);
        setReview(unwrap(reviewRes));
        setReplies(unwrap(repliesRes).content || []);
      } catch (err) {
        setError(getErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id]);

  if (loading) {
    return (
      <div className="page">
        <div className="page-loading"><LoadingSpinner size="lg" /></div>
      </div>
    );
  }

  if (error || !review) {
    return (
      <div className="page">
        <div className="alert alert--error">{error || 'Review not found'}</div>
        <Link to="/reviews" className="btn btn--ghost">← Back to Reviews</Link>
      </div>
    );
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <Link to="/reviews" className="back-link">← Reviews</Link>
          <h1 className="page-title">Review Detail</h1>
        </div>
        <Link to="/replies" className="btn btn--primary">Generate AI Reply</Link>
      </div>

      <div className="review-detail-grid">
        <div className="card">
          <div className="review-detail__header">
            <div>
              <h2>{review.customerName}</h2>
              <p className="text-muted">{review.customerEmail}</p>
            </div>
            <StarRating rating={review.rating} />
          </div>
          <p className="review-detail__text">{review.reviewText}</p>
          <div className="review-detail__meta">
            <Badge>{review.source}</Badge>
            <span>Business ID: {review.businessId}</span>
            <span>Date: {review.reviewDate}</span>
          </div>
        </div>

        <div className="card">
          <h2 className="card__title">AI Replies ({replies.length})</h2>
          {replies.length === 0 ? (
            <p className="empty-state">No replies generated for this review yet.</p>
          ) : (
            <div className="reply-list">
              {replies.map((reply) => (
                <div key={reply.id} className="reply-item">
                  <div className="reply-item__header">
                    <Badge variant={reply.status?.toLowerCase()}>{reply.status}</Badge>
                    <span className="text-muted">
                      {reply.createdAt ? new Date(reply.createdAt).toLocaleString() : ''}
                    </span>
                  </div>
                  <p className="reply-item__text">{reply.replyText}</p>
                  {reply.tone && <span className="text-muted">Tone: {reply.tone}</span>}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
