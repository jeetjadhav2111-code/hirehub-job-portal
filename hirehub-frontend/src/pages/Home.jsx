import { Link } from 'react-router-dom';

function Home() {
  return (
    <div className="container mt-5">
      <div className="row align-items-center min-vh-75">

        <div className="col-md-7">
          <h1 className="display-4 fw-bold">
            Find Your <span className="text-primary">Dream Job</span>
          </h1>

          <p className="lead text-muted mt-3">
            Discover job opportunities, connect with recruiters,
            and take the next step in your career with HireHub.
          </p>

          <div className="mt-4">
            <Link to="/jobs" className="btn btn-primary btn-lg me-3">
              Explore Jobs
            </Link>

            <Link to="/register" className="btn btn-outline-primary btn-lg">
              Get Started
            </Link>
          </div>
        </div>

        <div className="col-md-5 text-center mt-4 mt-md-0">
          <div className="bg-primary text-white rounded-4 p-5 shadow">
            <h2 className="fw-bold">HireHub</h2>
            <p className="mb-0">
              Your Career. Your Future.
            </p>
          </div>
        </div>

      </div>
    </div>
  );
}

export default Home;