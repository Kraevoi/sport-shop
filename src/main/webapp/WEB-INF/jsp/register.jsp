<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Регистрация"/>
<c:set var="nav" value="register"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="panel narrow">
    <h1>Регистрация</h1>
    <c:if test="${not empty errors}">
        <div class="alert"><ul><c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach></ul></div>
    </c:if>
    <form method="post" action="${ctx}/register" class="form">
        <label for="fullName">ФИО</label>
        <input id="fullName" name="fullName" type="text" maxlength="150" value="<c:out value='${form.fullName}'/>" required>

        <div class="row2">
            <div>
                <label for="country">Страна</label>
                <input id="country" name="country" type="text" maxlength="100" value="<c:out value='${form.country}'/>" required>
            </div>
            <div>
                <label for="city">Город</label>
                <input id="city" name="city" type="text" maxlength="100" value="<c:out value='${form.city}'/>" required>
            </div>
        </div>

        <div class="row2">
            <div>
                <label for="phone">Контактный телефон</label>
                <input id="phone" name="phone" type="tel" maxlength="25" value="<c:out value='${form.phone}'/>" required>
            </div>
            <div>
                <label for="email">E-mail</label>
                <input id="email" name="email" type="email" maxlength="150" value="<c:out value='${form.email}'/>" required>
            </div>
        </div>

        <div class="row2">
            <div>
                <label for="password">Пароль</label>
                <input id="password" name="password" type="password" minlength="6" autocomplete="new-password" required>
            </div>
            <div>
                <label for="password2">Повторите пароль</label>
                <input id="password2" name="password2" type="password" minlength="6" autocomplete="new-password" required>
            </div>
        </div>
        <span class="hint">Пароль — не меньше 6 символов. E-mail используется для входа.</span>

        <button type="submit" class="btn primary">Зарегистрироваться</button>
    </form>
    <p class="muted">Уже зарегистрированы? <a href="${ctx}/login">Войти</a>.</p>
</section>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
