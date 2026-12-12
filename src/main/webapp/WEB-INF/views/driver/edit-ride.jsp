<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %> <%@
taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Edit ride" />
  <jsp:param name="css" value="driver" />
  <jsp:param name="nav" value="myrides" />
</jsp:include>

<c:url var="updateUrl" value="/driver/rides/${rideId}/update" />

<main class="site-main page">
  <div class="container">
    <div class="page-header">
      <p class="eyebrow">Driver</p>
      <h1>Edit ride</h1>
      <p>
        Total seats can't be set lower than the seats already confirmed by
        passengers.
      </p>
    </div>

    <div class="card form-card-wide">
      <jsp:include page="/WEB-INF/views/common/flash.jsp" />
      <form:form
        method="post"
        action="${updateUrl}"
        modelAttribute="rideCreateRequest"
        novalidate="novalidate"
      >
        <%@ include file="/WEB-INF/views/driver/_ride-fields.jspf" %>
        <div class="card-actions">
          <button type="submit" class="btn btn-primary">Save changes</button>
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
