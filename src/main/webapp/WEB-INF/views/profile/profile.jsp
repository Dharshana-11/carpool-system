<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="My profile"/>
    <jsp:param name="css" value="profile"/>
    <jsp:param name="nav" value="profile"/>
</jsp:include>

<main class="site-main page">
    <div class="container">
        <div class="page-header">
            <p class="eyebrow">Account</p>
            <h1>My profile</h1>
        </div>

        <c:if test="${not empty successMessage}">
            <div class="alert alert-success" role="status"><c:out value="${successMessage}"/></div>
        </c:if>

        <div class="profile-grid">
            <section class="card" aria-labelledby="details-title">
                <h2 class="card-title" id="details-title">Personal details</h2>

                <div class="profile-identity">
                    <div class="avatar" aria-hidden="true">
                        <c:out value="${fn:toUpperCase(fn:substring(profile.fullName, 0, 1))}"/>
                    </div>
                    <p class="profile-name"><c:out value="${profile.fullName}"/></p>
                </div>

                <dl class="detail-list">
                    <div>
                        <dt>Email address</dt>
                        <dd><c:out value="${profile.email}"/></dd>
                    </div>
                    <div>
                        <dt>Phone number</dt>
                        <dd><c:out value="${profile.phone}"/></dd>
                    </div>
                </dl>

                <div class="card-actions">
                    <a class="btn btn-primary" href="<c:url value='/profile/edit'/>">Edit profile</a>
                    <a class="btn btn-outline" href="<c:url value='/profile/password'/>">Change password</a>
                </div>
            </section>

            <section class="card" aria-labelledby="account-title">
                <h2 class="card-title" id="account-title">Account information</h2>
                <dl class="detail-list">
                    <div>
                        <dt>Member since</dt>
                        <dd><c:out value="${profile.memberSince}"/></dd>
                    </div>
                    <div>
                        <dt>Status</dt>
                        <dd><span class="badge">${profile.active ? 'Active' : 'Inactive'}</span></dd>
                    </div>
                    <div>
                        <dt>Account type</dt>
                        <dd>Driver and passenger</dd>
                    </div>
                </dl>
            </section>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>