import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-primary">
      <div className="container">

        <Link className="navbar-brand fw-bold fs-4" to="/">
          HireHub
        </Link>

        <div className="d-flex gap-3 align-items-center">

          <Link className="nav-link text-white" to="/">
            Home
          </Link>

            <Link className="nav-link text-white" to="/jobs">
                 Explore Jobs
            </Link>

            {/* Show My Applications only to JOB_SEEKER */}
{user && user.role === 'JOB_SEEKER' && (
  <Link
    className="nav-link"
    to="/my-applications"
  >
    My Applications
  </Link>
)}

          {user ? (
            <>
              <span className="text-white">
                {user.fullName}
              </span>

              <button
                className="btn btn-light btn-sm"
                onClick={handleLogout}
              >
                Logout
              </button>
            </>
          ) : (
            <>
              <Link className="nav-link text-white" to="/login">
                Login
              </Link>

              <Link className="btn btn-light btn-sm" to="/register">
                Register
              </Link>
            </>
          )}

          {/* Show My Posted Jobs only to recruiters */}
{user && user.role === 'RECRUITER' && (
  <Link
    className="nav-link"
    to="/recruiter/my-jobs"
  >
    My Posted Jobs
  </Link>
)}


        </div>
      </div>
    </nav>
  );
}

export default Navbar;