<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Вход"/>
<c:set var="nav" value="login"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="panel narrow">
    <h1>Вход</h1>
    <c:if test="${not empty error}"><div class="alert"><c:out value="${error}"/></div></c:if>
    <form method="post" action="${ctx}/login" class="form">
        <input type="hidden" name="next" value="<c:out value='${next}'/>">
        <label for="email">E-mail</label>
        <input id="email" name="email" type="email" value="<c:out value='${email}'/>" autofocus required>
        <label for="password">Пароль</label>
        <input id="password" name="password" type="password" required>
        <button type="submit" class="btn primary">Войти</button>
    </form>
    <p class="muted">Нет учётной записи? <a href="${ctx}/register">Зарегистрируйтесь</a>.
        Для покупки регистрация не обязательна.</p>
</section>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
