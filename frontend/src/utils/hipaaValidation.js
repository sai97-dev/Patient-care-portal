/**
 * HIPAA-compliant input validation utilities
 * Ensures PHI (Protected Health Information) is handled safely
 */

/**
 * Validate patient registration form fields
 */
export const validatePatientForm = (formData) => {
  const errors = {};

  if (!formData.firstName?.trim()) {
    errors.firstName = 'First name is required';
  } else if (formData.firstName.length > 100) {
    errors.firstName = 'First name must be under 100 characters';
  }

  if (!formData.lastName?.trim()) {
    errors.lastName = 'Last name is required';
  }

  if (!formData.email?.trim()) {
    errors.email = 'Email is required';
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
    errors.email = 'Please enter a valid email address';
  }

  if (!formData.dateOfBirth) {
    errors.dateOfBirth = 'Date of birth is required';
  } else {
    const dob = new Date(formData.dateOfBirth);
    const today = new Date();
    if (dob >= today) errors.dateOfBirth = 'Date of birth must be in the past';
    if (today.getFullYear() - dob.getFullYear() > 150) errors.dateOfBirth = 'Invalid date of birth';
  }

  if (formData.phoneNumber && !/^[\d\s\-+()]{7,20}$/.test(formData.phoneNumber)) {
    errors.phoneNumber = 'Please enter a valid phone number';
  }

  return { isValid: Object.keys(errors).length === 0, errors };
};

/**
 * Validate insurance details
 */
export const validateInsuranceForm = (data) => {
  const errors = {};

  if (!data.insuranceProvider?.trim()) {
    errors.insuranceProvider = 'Insurance provider is required';
  }

  if (!data.insuranceMemberId?.trim()) {
    errors.insuranceMemberId = 'Member ID is required';
  } else if (!/^[A-Z0-9\-]{4,20}$/.test(data.insuranceMemberId.toUpperCase())) {
    errors.insuranceMemberId = 'Invalid member ID format';
  }

  return { isValid: Object.keys(errors).length === 0, errors };
};

/**
 * Sanitize PHI fields before display
 * Masks sensitive identifiers per HIPAA Minimum Necessary standard
 */
export const maskPHI = (value, type = 'default') => {
  if (!value) return '—';

  switch (type) {
    case 'ssn':
      return `***-**-${value.slice(-4)}`;
    case 'mrn':
      return `MRN-****${value.slice(-4)}`;
    case 'memberId':
      return `****${value.slice(-4)}`;
    case 'dob':
      // Show only year for non-clinical views
      return `**/**/  ${new Date(value).getFullYear()}`;
    case 'phone':
      return `(***) ***-${value.replace(/\D/g, '').slice(-4)}`;
    default:
      return value;
  }
};

/**
 * Validate medical record number format
 */
export const isValidMRN = (mrn) => {
  return /^MRN-[A-Z0-9]{6,12}$/.test(mrn?.toUpperCase());
};

/**
 * Check if a date string is a valid future appointment date
 */
export const isValidAppointmentDate = (dateStr) => {
  if (!dateStr) return false;
  const date = new Date(dateStr);
  const now = new Date();
  const maxFuture = new Date();
  maxFuture.setFullYear(maxFuture.getFullYear() + 1);

  return date > now && date <= maxFuture;
};

/**
 * Validate ICD-10 diagnosis code format
 */
export const isValidICD10 = (code) => {
  if (!code) return true; // optional field
  return /^[A-Z][0-9]{2}(\.[A-Z0-9]{1,4})?$/.test(code.toUpperCase());
};
