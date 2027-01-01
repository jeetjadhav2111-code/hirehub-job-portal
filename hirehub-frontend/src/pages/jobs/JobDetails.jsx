import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../../services/api';

function JobDetails() {
  const { id } = useParams();

  const [job, setJob] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [coverLetter, setCoverLetter] = useState('');
const [applicationMessage, setApplicationMessage] = useState('');
const [applying, setApplying] = useState(false);

  useEffect(() => {
    const fetchJob = async () => {
      try {
        const response = await api.get(`/jobs/${id}`);
        setJob(response.data);
      } catch (err) {
        setError(
          err.response?.data?.message || 'Failed to load job details.'
        );
      } finally {
        setLoading(false);
      }
    };

    fetchJob();
  }, [id]);


  const handleApply = async (e) => {
  e.preventDefault();

  setApplying(true);
  setApplicationMessage('');

  try {
    await api.post(`/applications/jobs/${id}`, {
      coverLetter,
    });

    setApplicationMessage('Application submitted successfully!');
    setCoverLetter('');
  } catch (err) {
    setApplicationMessage(
      err.response?.data?.message || 'Failed to submit application.'
    );
  } finally {
    setApplying(false);
  }
};

  if (loading) {
    return <h4 className="text-center mt-5">Loading job details...</h4>;
  }

  if (error) {
    return (
      <div className="alert alert-danger container mt-5">
        {error}
      </div>
    );
  }

  if (!job) {
    return <p className="text-center mt-5">Job not found.</p>;
  }

  return (
    <div className="container mt-5">
      <div className="card shadow border-0">
        <div className="card-body p-4">

          <h2 className="fw-bold">{job.title}</h2>
          <h5 className="text-primary">{job.companyName}</h5>

          <hr />

          <p><strong>Location:</strong> {job.location}</p>
          <p><strong>Employment Type:</strong> {job.employmentType}</p>
          <p><strong>Experience:</strong> {job.experienceLevel}</p>
          <p><strong>Salary:</strong> {job.salaryMin} - {job.salaryMax}</p>

          <h5 className="mt-4">Job Description</h5>
          {/* Job Application Form */}
<div className="mt-4">
  <h4 className="fw-bold">Apply for this Job</h4>

  {/* Display application success or error message */}
  {applicationMessage && (
    <div className="alert alert-info mt-3">
      {applicationMessage}
    </div>
  )}

  {/* Handle application form submission */}
  <form onSubmit={handleApply}>
    <div className="mb-3">
      <label className="form-label">Cover Letter</label>

      {/* Store the cover letter entered by the user */}
      <textarea
        className="form-control"
        rows="5"
        placeholder="Write your cover letter..."
        value={coverLetter}
        onChange={(e) => setCoverLetter(e.target.value)}
        required
      />
    </div>

    {/* Submit application to the backend */}
    <button
      type="submit"
      className="btn btn-primary"
      disabled={applying}
    >
      {applying ? 'Applying...' : 'Apply Now'}
    </button>
  </form>
</div>
          <p>{job.description}</p>

          <Link to="/jobs" className="btn btn-outline-primary mt-3">
            Back to Jobs
          </Link>

        </div>
      </div>
    </div>
  );
}

export default JobDetails;