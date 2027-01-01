import { useEffect, useState } from 'react';
import api from '../../services/api';
import { useNavigate } from 'react-router-dom';

function MyJobs() {

  // Store jobs posted by the logged-in recruiter
  const [jobs, setJobs] = useState([]);

  // Track API loading status
  const [loading, setLoading] = useState(true);

  // Store error messages
  const [error, setError] = useState('');
  
  const navigate = useNavigate();

  // Fetch recruiter jobs when the component loads
  useEffect(() => {
    const fetchMyJobs = async () => {
      try {
        // GET request to fetch jobs posted by the current recruiter
        const response = await api.get('/jobs/my-jobs');

        // Store the jobs returned by the backend
        setJobs(response.data);

      } catch (err) {
        // Display backend error message
        setError(
          err.response?.data?.message ||
          'Failed to load your jobs.'
        );
      } finally {
        // Stop loading after the API request finishes
        setLoading(false);
      }
    };

    fetchMyJobs();

  }, []);

  // Display loading message while fetching jobs
  if (loading) {
    return (
      <h4 className="text-center mt-5">
        Loading your jobs...
      </h4>
    );
  }

  // Display error if the API request fails
  if (error) {
    return (
      <div className="alert alert-danger container mt-5">
        {error}
      </div>
    );
  }

  return (
    <div className="container mt-5">
      <h2 className="fw-bold mb-4">My Posted Jobs</h2>

      {/* Check whether the recruiter has posted any jobs */}
      {jobs.length === 0 ? (
        <p className="text-muted">
          You have not posted any jobs yet.
        </p>
      ) : (
        /* Display each job in a separate card */
        <div className="row">
          {jobs.map((job) => (
            <div className="col-md-6 mb-4" key={job.id}>
              <div className="card shadow-sm border-0 h-100">
                <div className="card-body">

                  <h5 className="fw-bold">{job.title}</h5>

                  <p>
                    <strong>Company:</strong> {job.companyName}
                  </p>

                  <p>
                    <strong>Location:</strong> {job.location}
                  </p>

                  <p>
                    <strong>Employment:</strong> {job.employmentType}
                  </p>
                  {/* Display minimum and maximum salary */}
                <p>
                        <strong>Salary:</strong> ₹{job.salaryMin} - ₹{job.salaryMax}
                </p>

                  <p>
                    <strong>Status:</strong>{' '}
                    {job.active ? 'Active' : 'Inactive'}
                  </p>

                  {/* Navigate to edit job page */}
<button
  className="btn btn-warning mt-3"
  onClick={() => navigate(`/recruiter/edit-job/${job.id}`)}
>
  Edit Job
</button>

                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default MyJobs;