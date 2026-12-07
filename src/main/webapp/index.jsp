<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/includes/header.jsp" %>
<section class="hero">
    <p class="eyebrow">Term life planning, made legible</p>
    <h1>Find a policy that protects the years that matter.</h1>
    <p>Get an actuarial estimate for $100,000–$2,000,000 of term life coverage. Your inputs are checked in the browser and again on the server.</p>
</section>

<form id="quote-form" class="three-panel calculator-grid" action="<%= response.encodeURL(request.getContextPath() + "/quote") %>" method="post" novalidate>
    <section class="panel input-panel" aria-labelledby="inputs-title">
        <h2 id="inputs-title">Input parameters</h2>
        <div class="field">
            <label for="age">Age <output id="age-output">${empty form.age ? 35 : form.age}</output></label>
            <input id="age" name="age" type="range" min="18" max="65" value="${empty form.age ? 35 : form.age}" required>
            <input id="age-number" type="number" min="18" max="65" value="${empty form.age ? 35 : form.age}" aria-label="Age in years">
            <span class="field-error">${errors.age}</span>
        </div>
        <div class="field">
            <label for="coverage">Coverage amount <output id="coverage-output">$${empty form.coverageAmount ? 500000 : form.coverageAmount}</output></label>
            <input id="coverage" name="coverageAmount" type="range" min="100000" max="2000000" step="25000" value="${empty form.coverageAmount ? 500000 : form.coverageAmount}" required>
            <input id="coverage-number" type="number" min="100000" max="2000000" step="25000" value="${empty form.coverageAmount ? 500000 : form.coverageAmount}" aria-label="Coverage amount in dollars">
            <span class="field-error">${errors.coverageAmount}</span>
        </div>
        <div class="field">
            <label for="term">Term length</label>
            <select id="term" name="termYears" required>
                <option value="10" ${empty form.termYears || form.termYears == '10' ? 'selected' : ''}>10 years</option>
                <option value="15" ${form.termYears == '15' ? 'selected' : ''}>15 years</option>
                <option value="20" ${form.termYears == '20' ? 'selected' : ''}>20 years</option>
                <option value="30" ${form.termYears == '30' ? 'selected' : ''}>30 years</option>
            </select>
            <span class="field-error">${errors.termYears}</span>
        </div>
        <fieldset class="field"><legend>Gender</legend>
            <label><input type="radio" name="gender" value="M" ${empty form.gender || form.gender == 'M' ? 'checked' : ''}> M</label>
            <label><input type="radio" name="gender" value="F" ${form.gender == 'F' ? 'checked' : ''}> F</label>
            <span class="field-error">${errors.gender}</span>
        </fieldset>
        <fieldset class="field"><legend>Tobacco use</legend>
            <label><input type="radio" name="tobaccoUse" value="non-smoker" ${empty form.tobaccoUse || form.tobaccoUse == 'non-smoker' ? 'checked' : ''}> Non-smoker</label>
            <label><input type="radio" name="tobaccoUse" value="smoker" ${form.tobaccoUse == 'smoker' ? 'checked' : ''}> Smoker</label>
            <span class="field-error">${errors.tobaccoUse}</span>
        </fieldset>
        <p id="client-error" class="field-error" role="alert"></p>
        <button class="button primary" type="submit" name="action" value="calculate">Calculate estimate</button>
    </section>

    <section class="panel breakdown-placeholder" aria-labelledby="breakdown-title">
        <h2 id="breakdown-title">Premium breakdown</h2>
        <div class="empty-state"><span aria-hidden="true">✦</span><p>Your monthly premium, annual premium, and term total appear here after calculation.</p></div>
        <p class="fine-print">Estimates use the exact rate row selected by your age bracket, gender, tobacco status, and term. They are not an insurance offer.</p>
    </section>

    <section class="panel visual-panel" aria-labelledby="visual-title">
        <h2 id="visual-title">Visual comparison</h2>
        <p class="muted">Longer terms generally trade a higher monthly premium for more years of protection.</p>
        <svg class="term-chart" viewBox="0 0 360 220" role="img" aria-label="Illustrative relative term comparison">
            <line x1="58" y1="186" x2="340" y2="186" class="axis"/>
            <rect id="bar-10" x="74" y="126" width="38" height="60" rx="5" class="chart-bar"/><text x="74" y="207">10y</text>
            <rect id="bar-15" x="136" y="104" width="38" height="82" rx="5" class="chart-bar"/><text x="136" y="207">15y</text>
            <rect id="bar-20" x="198" y="76" width="38" height="110" rx="5" class="chart-bar active"/><text x="198" y="207">20y</text>
            <rect id="bar-30" x="260" y="34" width="38" height="152" rx="5" class="chart-bar"/><text x="260" y="207">30y</text>
            <text x="12" y="26" class="chart-label">relative monthly cost</text>
        </svg>
        <p class="fine-print">The highlighted bar updates with your selected term; your calculated result includes the actual amount.</p>
    </section>
</form>
<script src="<%= response.encodeURL(request.getContextPath() + "/assets/calculator.js") %>"></script>
<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
