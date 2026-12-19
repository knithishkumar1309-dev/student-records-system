// Client-side validation. The Java backend enforces the same rules.
const EMAIL = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

export function validateStudent(values) {
  const errors = {};
  const name = values.name.trim();
  const email = values.email.trim();
  const course = values.course.trim();
  const age = values.age.toString().trim();

  if (!name) errors.name = 'Name is required';
  else if (name.length < 2 || name.length > 100) errors.name = 'Name must be 2 to 100 characters';

  if (!email) errors.email = 'Email is required';
  else if (email.length > 150 || !EMAIL.test(email)) errors.email = 'Enter a valid email address';

  if (!age) errors.age = 'Age is required';
  else if (!/^\d+$/.test(age)) errors.age = 'Age must be a whole number';
  else if (Number(age) < 15 || Number(age) > 100) errors.age = 'Age must be between 15 and 100';

  if (!course) errors.course = 'Course is required';
  else if (course.length > 100) errors.course = 'Course must be at most 100 characters';

  return errors;
}
