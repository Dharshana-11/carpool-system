<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Not found" />
  <jsp:param name="css" value="driver" />
</jsp:include>
<main class="site-main page">
  <div class="container">
    <div class="empty-state">
      <p class="eyebrow">404</p>
      <h1>We couldn't find that</h1>
      <p><c:out value="${message}" /></p>
      <a class="btn btn-primary" href="<c:url value='/driver/dashboard'/>"
        >Back to dashboard</a
      >
    </div>
  </div>
</main>
<jsp:include page="/WEB-INF/views/common/footer.jsp" />
