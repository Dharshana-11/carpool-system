<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Find a Ride" />
  <jsp:param name="css" value="ride-search" />
  <jsp:param name="nav" value="rides" />
</jsp:include>

<style>
  :root {
    --background: #f1fdbc;
    --dark-green: #262d0e;
    --lime: #bee626;
    --text: #141412;
    --sage: #d0d49f;
  }

  * {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
  }

  body {
    background: var(--background);
    color: var(--text);
    font-family: "Inter", sans-serif;
    min-height: 100vh;
  }

  .hero {
    padding: 75px 20px 35px;
    text-align: center;
  }

  .eyebrow {
    font-family: "Oswald", sans-serif;
    letter-spacing: 3px;
    text-transform: uppercase;
    margin-bottom: 15px;
    color: var(--dark-green);
  }

  h1 {
    font-family: "Playfair Display", serif;
    font-size: clamp(38px, 6vw, 64px);
    color: var(--dark-green);
    margin-bottom: 15px;
  }

  .subtitle {
    font-size: 15px;
    color: #555943;
  }

  .search-container {
    max-width: 900px;
    margin: 20px auto 80px;
    padding: 0 20px;
  }

  .search-card {
    background: white;
    padding: 38px;
    border-radius: 18px;
    box-shadow: 0 12px 35px rgba(38, 45, 14, 0.1);
  }

  .section-title {
    font-family: "Oswald", sans-serif;
    font-size: 22px;
    color: var(--dark-green);
    margin-bottom: 25px;
  }

  .form-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 22px;
  }

  .form-group {
    display: flex;
    flex-direction: column;
    gap: 9px;
  }

  label {
    font-size: 13px;
    font-weight: 600;
  }

  input {
    width: 100%;
    padding: 15px;
    border: 1px solid var(--sage);
    border-radius: 9px;
    font-family: "Inter", sans-serif;
    font-size: 14px;
    outline: none;
  }

  input:focus {
    border-color: var(--dark-green);
    box-shadow: 0 0 0 3px rgba(190, 230, 38, 0.25);
  }

  .search-button {
    width: 100%;
    margin-top: 28px;
    padding: 16px;
    border: none;
    border-radius: 9px;
    background: var(--lime);
    color: var(--dark-green);
    font-size: 15px;
    font-weight: 700;
    cursor: pointer;
    transition: 0.3s;
  }

  .search-button:hover {
    background: var(--dark-green);
    color: white;
  }

  @media (max-width: 600px) {
    .form-grid {
      grid-template-columns: 1fr;
    }

    .search-card {
      padding: 24px 18px;
    }

    .hero {
      padding-top: 50px;
    }
  }
</style>

<section class="hero">
  <p class="eyebrow">Travel Together · Save Together</p>

  <h1>Find Your Perfect Ride.</h1>

  <p class="subtitle">Your journey starts with the right people.</p>
</section>

<div class="search-container">
  <div class="search-card">
    <h2 class="section-title">SEARCH FOR A RIDE</h2>

    <form action="<c:url value='/rides/results'/>" method="get">
      <div class="form-grid">
        <div class="form-group">
          <label for="source">FROM</label>

          <input
            type="text"
            id="source"
            name="source"
            placeholder="Enter starting location"
            required
          />
        </div>

        <div class="form-group">
          <label for="destination">TO</label>

          <input
            type="text"
            id="destination"
            name="destination"
            placeholder="Enter destination"
            required
          />
        </div>

        <div class="form-group">
          <label for="departureDate">TRAVEL DATE</label>

          <input type="date" id="departureDate" name="departureDate" required />
        </div>

        <div class="form-group">
          <label for="seatsRequired">NUMBER OF SEATS</label>

          <input
            type="number"
            id="seatsRequired"
            name="seatsRequired"
            min="1"
            value="1"
            required
          />
        </div>
      </div>

      <button type="submit" class="search-button">
        FIND AVAILABLE RIDES →
      </button>
    </form>
  </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
