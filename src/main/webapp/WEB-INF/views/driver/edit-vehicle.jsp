<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %> <%@
taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Edit vehicle" />
  <jsp:param name="css" value="driver" />
  <jsp:param name="nav" value="vehicles" />
</jsp:include>

<c:url var="updateUrl" value="/driver/vehicles/${vehicleId}/update" />

<main class="site-main page">
  <div class="container">
    <div class="page-header">
      <p class="eyebrow">Driver</p>
      <h1>Edit vehicle</h1>
    </div>

    <div class="card form-card">
      <jsp:include page="/WEB-INF/views/common/flash.jsp" />
      <form:form
        method="post"
        action="${updateUrl}"
        modelAttribute="vehicleRequest"
        novalidate="novalidate"
      >
        <%@ include file="/WEB-INF/views/driver/_vehicle-fields.jspf" %>
        <div class="card-actions">
          <button type="submit" class="btn btn-primary">Save changes</button>
          <a class="btn btn-outline" href="<c:url value='/driver/vehicles'/>"
            >Cancel</a
          >
        </div>
      </form:form>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
