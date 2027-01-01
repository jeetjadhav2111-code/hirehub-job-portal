import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../../services/api';

function Jobs() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchTitle, setSearchTitle] = useState('');
  const [searchLocation, setSearchLocation] = useState('');

  useEffect(() => {
    const fetchJobs = async () => {
      try {
        const response = await api.get('/jobs');
        setJobs(response.data);
      } catch (err) {
        setError(
          err.response?.data?.message || 'Failed to load jobs.'
        );
      } finally {
        setLoading(false);
      }
    };

    fetchJobs();
  }, []);

  if (loading) {
    return <h4 className="text-center mt-5">Loading jobs...</h4>;
  }

  if (error) {
    return (
      <div className="alert alert-danger container mt-5">
        {error}
      </div>
    );
  }

  return (
    <div className="container mt-5">
      <h2 className="fw-bold mb-4">Available Jobs</h2>
      <div className="mb-4">
  <input
    type="text"
    className="form-control"
    placeholder="Search jobs by title..."
    value={searchTitle}
    onChange={(e) => setSearchTitle(e.target.value)}
  />
  <input
  type="text"
  className="form-control mt-2"
  placeholder="Search jobs by location..."
  value={searchLocation}
  onChange={(e) => setSearchLocation(e.target.value)}
/>

<button
  className="btn btn-outline-secondary mt-2"
  onClick={() => {
    setSearchTitle('');
    setSearchLocation('');
  }}
>
  Clear Search
</button>
</div>

    {jobs.filter((job) =>
  job.title.toLowerCase().includes(searchTitle.toLowerCase()) &&
  job.location.toLowerCase().includes(searchLocation.toLowerCase())
).length === 0 ? (
                <p className="text-muted">
                            No matching jobs found.
                </p>
    ) : (
        <div className="row">
        {jobs
                .filter((job) =>
                 job.title.toLowerCase().includes(searchTitle.toLowerCase())
                )
        .map((job) => (
            <div className="col-md-6 mb-4" key={job.id}>
              <div className="card shadow-sm border-0 h-100">
                <div className="card-body">

                  <h5 className="fw-bold">{job.title}</h5>

                  <p className="text-muted">
                    {job.companyName}
                  </p>

                  <p>
                    <strong>Location:</strong> {job.location}
                  </p>

                  <p>
                    <strong>Employment:</strong> {job.employmentType}
                  </p>

                  <p>
                    <strong>Salary:</strong> ₹{job.salaryMin} - ₹{job.salaryMax}
                  </p>

                  <p>{job.description}</p>

                  <Link
                    to={`/jobs/${job.id}`}
                    className="btn btn-primary mt-3"
                  >
                    View Details
                  </Link>

                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default Jobs;