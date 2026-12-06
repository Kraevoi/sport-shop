<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="${category.id == 0 ? 'Новая категория' : 'Изменение категории'}"/>
<c:set var="nav" value="admin"/>
<c:set var="sub" value="categories"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>
<%@ include file="/WEB-INF/jsp/fragments/admin-nav.jspf" %>

<section class="panel narrow">
    <h1><c:out value="${title}"/></h1>
    <c:if test="${not empty errors}">
        <div class="alert"><ul><c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach></ul></div>
    </c:if>
    <form method="post" action="${ctx}/admin/categories/save" class="form">
        <input type="hidden" name="id" value="${category.id}">
        <label for="name">Название</label>
        <input id="name" name="name" type="text" maxlength="100" value="<c:out value='${category.name}'/>" required>
        <label for="description">Описание</label>
        <textarea id="description" name="description" rows="3" maxlength="300"><c:out value="${category.description}"/></textarea>
        <div class="btnrow">
            <button type="submit" class="btn primary">Сохранить</button>
            <a href="${ctx}/admin/categories" class="btn">Отмена</a>
        </div>
    </form>
</section>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
