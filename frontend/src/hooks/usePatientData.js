import { useState, useEffect, useCallback } from 'react';
import api from '../utils/api';

/**
 * Custom hook to fetch and manage patient data
 * Handles loading state, error state, and refetch capability
 */
const usePatientData = (patientId) => {
  const [patient, setPatient]   = useState(null);
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState(null);

  const fetchPatient = useCallback(async () => {
    if (!patientId) return;
    setLoading(true);
    setError(null);
    try {
      const { data } = await api.get(`/patients/${patientId}`);
      setPatient(data.data);
    } catch (err) {
      const message = err.response?.data?.message || 'Failed to load patient data';
      setError(message);
      console.error(`usePatientData error for patient ${patientId}:`, err);
    } finally {
      setLoading(false);
    }
  }, [patientId]);

  useEffect(() => {
    fetchPatient();
  }, [fetchPatient]);

  return { patient, loading, error, refetch: fetchPatient };
};

export default usePatientData;
