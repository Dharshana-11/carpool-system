<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Log in" />
  <jsp:param name="css" value="auth" />
  <jsp:param name="nav" value="login" />
</jsp:include>

<main class="site-main auth-page">
  <section class="auth-aside">
    <p class="eyebrow">Welcome back</p>
    <h2>Your next journey starts here.</h2>
    <p>
      Log in to manage your vehicles, publish rides and track your bookings.
    </p>
  </section>

  <section class="auth-panel">
    <div class="auth-card">
      <p class="eyebrow">Log in</p>
      <h1 class="auth-title">Sign in to RideShare</h1>

      <c:if test="${param.error != null}">
        <div class="alert alert-error" role="alert">
          Invalid email or password.
        </div>
      </c:if>
      <c:if test="${param.logout != null}">
        <div class="alert alert-success" role="status">
          You have been logged out.
        </div>
      </c:if>
      <c:if test="${param.registered != null}">
        <div class="alert alert-success" role="status">
          Registration successful. Please log in.
        </div>
      </c:if>

      <form method="post" action="<c:url value='/login'/>">
        <input
          type="hidden"
          name="${_csrf.parameterName}"
          value="${_csrf.token}"
        />

        <div class="form-group">
          <label for="email">Email address</label>
          <input
            class="form-control"
            type="email"
            id="email"
            name="email"
            autocomplete="email"
            required
            autofocus
          />
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <input
            class="form-control"
            type="password"
            id="password"
            name="password"
            autocomplete="current-password"
            required
          />
        </div>

        <button type="submit" class="btn btn-primary btn-block">Log in</button>
      </form>

      <p class="auth-switch">
        New here? <a href="<c:url value='/register'/>">Create an account</a>
      </p>
    </div>
  </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
