<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Home" />
  <jsp:param name="css" value="home" />
  <jsp:param name="nav" value="home" />
</jsp:include>

<main class="site-main">
  <section class="hero">
    <div class="container">
      <p class="eyebrow">Carpooling made simple</p>
      <h1>Share your ride. Share your journey.</h1>
      <p>
        Connect with drivers and passengers on your route and split the cost of
        every trip.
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
  </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
