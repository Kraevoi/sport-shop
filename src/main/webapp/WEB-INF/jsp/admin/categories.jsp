<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Категории"/>
<c:set var="nav" value="admin"/>
<c:set var="sub" value="categories"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>
<%@ include file="/WEB-INF/jsp/fragments/admin-nav.jspf" %>

<div class="pagehead">
    <h1>Категории товаров</h1>
    <a class="btn primary" href="${ctx}/admin/categories/new">Добавить категорию</a>
</div>

<div class="tablewrap">
    <table class="table">
        <thead><tr><th>Название</th><th>Описание</th><th>Товаров</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="c" items="${categories}">
            <tr>
                <td><strong><c:out value="${c.name}"/></strong></td>
                <td><c:out value="${c.description}"/></td>
                <td>${c.productCount}</td>
                <td class="actions">
                    <a href="${ctx}/admin/categories/edit?id=${c.id}">Изменить</a>
                    <form method="post" action="${ctx}/admin/categories/delete" class="inline"
                          onsubmit="return confirm('Удалить категорию?');">
                        <input type="hidden" name="id" value="${c.id}">
                        <button type="submit" class="linkbtn danger">Удалить</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty categories}"><tr><td colspan="4" class="muted">Категорий пока нет.</td></tr></c:if>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
