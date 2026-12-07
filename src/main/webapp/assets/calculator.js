(() => {
  const form = document.getElementById('quote-form');
  if (!form) return;
  const age = document.getElementById('age');
  const ageNumber = document.getElementById('age-number');
  const coverage = document.getElementById('coverage');
  const coverageNumber = document.getElementById('coverage-number');
  const ageOutput = document.getElementById('age-output');
  const coverageOutput = document.getElementById('coverage-output');
  const clientError = document.getElementById('client-error');
  const term = document.getElementById('term');

  const setAge = value => { age.value = value; ageNumber.value = value; ageOutput.textContent = value; };
  const setCoverage = value => {
    coverage.value = value;
    coverageNumber.value = value;
    coverageOutput.textContent = '$' + Number(value || 0).toLocaleString('en-US');
  };
  age.addEventListener('input', () => setAge(age.value));
  ageNumber.addEventListener('input', () => setAge(ageNumber.value));
  coverage.addEventListener('input', () => setCoverage(coverage.value));
  coverageNumber.addEventListener('input', () => setCoverage(coverageNumber.value));
  term.addEventListener('change', () => {
    document.querySelectorAll('.chart-bar').forEach(bar => bar.classList.toggle('active', bar.id === 'bar-' + term.value));
  });

  form.addEventListener('submit', event => {
    const a = Number(age.value), c = Number(coverage.value);
    const validTerm = ['10', '15', '20', '30'].includes(term.value);
    const selectedGender = form.querySelector('input[name="gender"]:checked');
    const selectedTobacco = form.querySelector('input[name="tobaccoUse"]:checked');
    if (!Number.isInteger(a) || a < 18 || a > 65 || !Number.isFinite(c) || c < 100000 || c > 2000000 || !validTerm || !selectedGender || !selectedTobacco) {
      event.preventDefault();
      clientError.textContent = 'Please complete every field within the displayed limits.';
      return;
    }
    clientError.textContent = '';
  });
})();
