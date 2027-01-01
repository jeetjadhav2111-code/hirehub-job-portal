import { useEffect, useState } from 'react';
import api from '../../services/api';

function MyApplications() {

  // Store the logged-in user's applications
  const [applications, setApplications] = useState([]);

  // Track API loading status
  const [loading, setLoading] = useState(true);

  // Store API error messages
  const [error, setError] = useState('');

  // Fetch applications when the component loads
  useEffect(() => {
    const fetchApplications = async () => {
      try {
        // GET request to Spring Boot backend
        const response = await api.get('/applications/my');

        // Save API response in React state
        setApplications(response.data);

      } catch (err) {
        // Display backend error message
        setError(
          err.response?.data?.message ||
          'Failed to load applications.'
        );
      } finally {
        // Stop loading after success or failure
        setLoading(false);
      }
    };

    fetchApplications();

  }, []);

// Show loading message while fetching applications
if (loading) {
  return (
    <h4 className="text-center mt-5">
      Loading applications...
    </h4>
  );
}

// Show error if API request fails
if (error) {
  return (
    <div className="alert alert-danger container mt-5">
      {error}
    </div>
  );
}

return (
  <div className="container mt-5">
      <h2 className="fw-bold">My Applications</h2>
      {/* Show message when no applications exist */}
{applications.length === 0 ? (
  <p className="text-muted mt-3">
    You have not applied for any jobs yet.
  </p>
) : (

  /* Display all submitted applications */
  <div className="row mt-4">
    {applications.map((application) => (
      <div className="col-md-6 mb-4" key={application.id}>

        <div className="card shadow-sm border-0 h-100">
          <div className="card-body">

            {/* Job title */}
            <h5 className="fw-bold">
              {application.jobTitle}
            </h5>

            {/* Application status */}
            <p>
              <strong>Status:</strong>{' '}
              {application.status}
            </p>

            {/* Cover letter */}
            <p>
              <strong>Cover Letter:</strong>
            </p>
            <p>{application.coverLetter}</p>

          </div>
        </div>

      </div>
    ))}
  </div>
)}
    </div>
  );
}

export default MyApplications;