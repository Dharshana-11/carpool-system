<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %> <%@
taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Publish a ride" />
  <jsp:param name="css" value="driver" />
  <jsp:param name="nav" value="myrides" />
</jsp:include>

<c:url var="saveUrl" value="/driver/rides" />

<main class="site-main page">
  <div class="container">
    <div class="page-header">
      <p class="eyebrow">Driver</p>
      <h1>Publish a ride</h1>
      <p>Tell passengers where you're going and what a seat costs.</p>
    </div>

    <div class="card form-card-wide">
      <jsp:include page="/WEB-INF/views/common/flash.jsp" />
      <form:form
        method="post"
        action="${saveUrl}"
        modelAttribute="rideCreateRequest"
        novalidate="novalidate"
      >
        <%@ include file="/WEB-INF/views/driver/_ride-fields.jspf" %>
        <div class="card-actions">
          <button type="submit" class="btn btn-primary">Publish ride</button>
          <a class="btn btn-outline" href="<c:url value='/driver/rides'/>"
            >Cancel</a
          >
        </div>
      </form:form>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
<script src="<c:url value='/assets/js/ride-form.js'/>"></script>
