<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Edit profile"/>
    <jsp:param name="css" value="profile"/>
    <jsp:param name="nav" value="profile"/>
</jsp:include>

<c:url var="updateUrl" value="/profile/update"/>

<main class="site-main page">
    <div class="container">
        <div class="page-header">
            <p class="eyebrow">Account</p>
            <h1>Edit profile</h1>
        </div>

        <div class="card form-card">
            <form:form method="post" action="${updateUrl}" modelAttribute="profileUpdateRequest" novalidate="novalidate">

                <div class="form-group">
                    <label for="email">Email address</label>
                    <input class="form-control" type="email" id="email" value="<c:out value='${profile.email}'/>" readonly>
                    <p class="field-hint">Your email is your login ID and can't be changed.</p>
                </div>

                <div class="form-group">
                    <form:label path="fullName">Full name</form:label>
                    <form:input path="fullName" cssClass="form-control" cssErrorClass="form-control input-error"
                                autocomplete="name" maxlength="100"/>
                    <form:errors path="fullName" cssClass="field-error" element="p"/>
                </div>

                <div class="form-group">
                    <form:label path="phone">Phone number</form:label>
                    <form:input path="phone" type="tel" cssClass="form-control" cssErrorClass="form-control input-error"
                                autocomplete="tel" maxlength="15"/>
                    <form:errors path="phone" cssClass="field-error" element="p"/>
                </div>

                <div class="card-actions">
                    <button type="submit" class="btn btn-primary">Save changes</button>
                    <a class="btn btn-outline" href="<c:url value='/profile'/>">Cancel</a>
                </div>
            </form:form>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>