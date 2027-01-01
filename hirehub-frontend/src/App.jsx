import { Routes, Route } from 'react-router-dom';

import Navbar from './components/layout/Navbar';
import Home from './pages/Home';
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import Jobs from './pages/jobs/Jobs';
import ProtectedRoute from './services/routes/ProtectedRoute';
import JobDetails from './pages/jobs/JobDetails';
import MyApplications from './pages/applications/MyApplications';
import MyJobs from './pages/recruiter/MyJobs';

function App() {
  return (
    <>
      <Navbar />

      <Routes>
        <Route path="/" element={<Home />} />

        <Route path="/login" element={<Login />} />

        <Route path="/register" element={<Register />} />

        <Route
          path="/jobs"
          element={
            <ProtectedRoute>
              <Jobs />
            </ProtectedRoute>
          }
        />

        <Route
  path="/jobs/:id"
  element={
    <ProtectedRoute>
      <JobDetails />
    </ProtectedRoute>
  }
/>
        {/* JOB_SEEKER My Applications Page */}
<Route
  path="/my-applications"
  element={
    <ProtectedRoute allowedRoles={['JOB_SEEKER']}>
      <MyApplications />
    </ProtectedRoute>
  }
/>


{/* Recruiter My Posted Jobs Page */}
<Route
  path="/recruiter/my-jobs"
  element={
    <ProtectedRoute allowedRoles={['RECRUITER']}>
      <MyJobs />
    </ProtectedRoute>
  }
/>




      </Routes>
    </>
  );
}

export default App;