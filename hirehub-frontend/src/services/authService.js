import api from './api';

// Login user
export const loginUser = async (loginData) => {
  const response = await api.post('/auth/login', loginData);
  return response.data;
};

// Register new user
export const registerUser = async (registerData) => {
  const response = await api.post('/users', registerData);
  return response.data;
};