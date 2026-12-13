<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Share your ride" />
  <jsp:param name="css" value="home" />
  <jsp:param name="nav" value="home" />
</jsp:include>

<main class="site-main">
  <section class="hero">
    <div class="container hero-grid">
      <div>
        <p class="eyebrow">Carpooling made simple</p>
        <h1>Share your ride. Share your journey.</h1>
        <p class="hero-lead">
          RideShare connects drivers and passengers travelling the same way, so
          every trip costs less and feels better.
        </p>
        <div class="hero-actions">
          <a class="btn btn-primary" href="<c:url value='/rides/search'/>"
            >Find a Ride</a
          >
          <a class="btn btn-secondary" href="<c:url value='/driver/rides/new'/>"
            >Offer a Ride</a
          >
        </div>
      </div>

      <div class="hero-art" aria-hidden="true">
        <svg
          viewBox="0 0 520 380"
          xmlns="http://www.w3.org/2000/svg"
          role="img"
        >
          <rect width="520" height="380" rx="28" fill="#262D0E" />
          <path
            d="M40 300 C 140 120, 300 340, 480 90"
            fill="none"
            stroke="#BEE626"
            stroke-width="5"
            stroke-dasharray="3 14"
            stroke-linecap="round"
          />
          <circle cx="40" cy="300" r="12" fill="#F1FDBC" />
          <circle cx="190" cy="215" r="9" fill="#D0D49F" />
          <circle cx="320" cy="215" r="9" fill="#D0D49F" />
          <circle cx="480" cy="90" r="12" fill="#BEE626" />
          <g transform="translate(150 255)">
            <rect x="0" y="30" width="220" height="56" rx="18" fill="#BEE626" />
            <path d="M40 30 L70 0 H150 L184 30 Z" fill="#BEE626" />
            <path
              d="M56 28 L78 8 H110 V28 Z M118 28 V8 H146 L168 28 Z"
              fill="#F1FDBC"
            />
            <circle cx="55" cy="88" r="20" fill="#141412" />
            <circle cx="55" cy="88" r="8" fill="#D0D49F" />
            <circle cx="165" cy="88" r="20" fill="#141412" />
            <circle cx="165" cy="88" r="8" fill="#D0D49F" />
          </g>
          <text
            x="40"
            y="52"
            fill="#F1FDBC"
            font-family="Playfair Display, Georgia, serif"
            font-size="26"
          >
            Chennai &#8594; Pondicherry
          </text>
          <text
            x="40"
            y="78"
            fill="#D0D49F"
            font-family="Inter, Arial, sans-serif"
            font-size="15"
          >
            3 seats left &#183; 2 stops
          </text>
        </svg>
      </div>
    </div>
  </section>

  <section class="section" id="how-it-works">
    <div class="container">
      <p class="eyebrow">How it works</p>
      <h2>Three steps to a shared journey</h2>
      <div class="steps">
        <div class="step">
          <span class="step-num">01</span>
          <h3>Publish or search</h3>
          <p>
            Drivers publish a route with stops and a price per seat. Passengers
            search for rides along their way.
          </p>
        </div>
        <div class="step">
          <span class="step-num">02</span>
          <h3>Request a seat</h3>
          <p>
            Passengers request seats and drivers confirm, so everyone knows who
            is travelling.
          </p>
        </div>
        <div class="step">
          <span class="step-num">03</span>
          <h3>Travel together</h3>
          <p>
            Meet at the pick-up point, share the ride and split the cost fairly.
          </p>
        </div>
      </div>
    </div>
  </section>

  <section class="section section-dark">
    <div class="container">
      <p class="eyebrow">Features</p>
      <h2>Built for everyday journeys</h2>
      <div class="feature-grid">
        <div class="feature">
          <h3>One account, two roles</h3>
          <p>
            Offer rides one day and book seats the next, all with the same
            login.
          </p>
        </div>
        <div class="feature">
          <h3>Multi-stop routes</h3>
          <p>
            Drivers list stops in order so passengers can join along the way.
          </p>
        </div>
        <div class="feature">
          <h3>Manage your vehicles</h3>
          <p>
            Keep your vehicles on file and choose one each time you publish.
          </p>
        </div>
        <div class="feature">
          <h3>Secure by design</h3>
          <p>
            Passwords are encrypted and every action is tied to your own
            account.
          </p>
        </div>
      </div>
    </div>
  </section>

  <section class="section">
    <div class="container">
      <p class="eyebrow">Why carpool</p>
      <h2>Good for your wallet and your city</h2>
      <div class="benefit-grid">
        <div class="benefit">
          <h3>Lower costs</h3>
          <p>Split fuel and tolls between everyone on board.</p>
        </div>
        <div class="benefit">
          <h3>Fewer cars</h3>
          <p>
            Fewer vehicles on the road means less traffic and fewer emissions.
          </p>
        </div>
        <div class="benefit">
          <h3>Better company</h3>
          <p>Turn a solo commute into a friendly shared trip.</p>
        </div>
        <div class="benefit">
          <h3>Simple and clear</h3>
          <p>See the route, time and price before you commit.</p>
        </div>
      </div>
    </div>
  </section>

  <section class="cta-band">
    <div class="container cta-inner">
      <h2>Ready for your next trip?</h2>
      <div class="hero-actions">
        <a class="btn btn-primary" href="<c:url value='/register'/>"
          >Create an account</a
        >
        <a class="btn btn-ghost-light" href="<c:url value='/rides'/>"
          >Browse rides</a
        >
      </div>
    </div>
  </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
