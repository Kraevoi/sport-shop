<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="code" value="${pageContext.errorData.statusCode}"/>
<c:set var="title" value="Ошибка"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="panel narrow">
    <h1>
        <c:choose>
            <c:when test="${code == 403}">Нет доступа</c:when>
            <c:when test="${code == 404}">Страница не найдена</c:when>
            <c:otherwise>Что-то пошло не так</c:otherwise>
        </c:choose>
    </h1>
    <p>
        <c:choose>
            <c:when test="${code == 403}">У вас нет прав для просмотра этой страницы.</c:when>
            <c:when test="${code == 404}">Такой страницы или товара не существует.</c:when>
            <c:otherwise>Произошла внутренняя ошибка. Проверьте, что SQL Server запущен, и повторите действие.</c:otherwise>
        </c:choose>
    </p>
    <a class="btn primary" href="${ctx}/catalog">В каталог</a>
</section>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
