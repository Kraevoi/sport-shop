<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Товары"/>
<c:set var="nav" value="admin"/>
<c:set var="sub" value="products"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>
<%@ include file="/WEB-INF/jsp/fragments/admin-nav.jspf" %>

<div class="pagehead">
    <h1>Товары</h1>
    <a class="btn primary" href="${ctx}/admin/products/new">Добавить товар</a>
</div>

<form method="get" action="${ctx}/admin/products" class="searchbar">
    <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="Название, бренд или категория">
    <button type="submit" class="btn">Найти</button>
    <c:if test="${not empty q}"><a href="${ctx}/admin/products" class="btn">Сбросить</a></c:if>
</form>

<div class="tablewrap">
    <table class="table">
        <thead>
        <tr><th></th><th>Название</th><th>Бренд</th><th>Категория</th><th>Цвет</th><th>Цена</th><th>Остаток</th><th>Статус</th><th></th></tr>
        </thead>
        <tbody>
        <c:forEach var="p" items="${products}">
            <tr>
                <td class="cartimg small">
                    <c:set var="img" value="${p}"/>
                    <%@ include file="/WEB-INF/jsp/fragments/image.jspf" %>
                </td>
                <td><a href="${ctx}/product?id=${p.id}"><strong><c:out value="${p.name}"/></strong></a></td>
                <td><c:out value="${p.brand}"/></td>
                <td><c:out value="${p.categoryName}"/></td>
                <td><c:out value="${p.color}"/></td>
                <td><fmt:formatNumber value="${p.price}" minFractionDigits="0" maxFractionDigits="2"/> ₽</td>
                <td>${p.totalStock} шт.</td>
                <td><span class="res ${p.active ? 'win' : 'draw'}">${p.active ? 'в каталоге' : 'скрыт'}</span></td>
                <td class="actions">
                    <a href="${ctx}/admin/products/edit?id=${p.id}">Изменить</a>
                    <form method="post" action="${ctx}/admin/products/toggle" class="inline">
                        <input type="hidden" name="id" value="${p.id}">
                        <button type="submit" class="linkbtn dark">${p.active ? 'Скрыть' : 'Опубликовать'}</button>
                    </form>
                    <form method="post" action="${ctx}/admin/products/delete" class="inline"
                          onsubmit="return confirm('Удалить товар? Действие нельзя отменить. В истории заказов он сохранится.');">
                        <input type="hidden" name="id" value="${p.id}">
                        <button type="submit" class="linkbtn danger">Удалить</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty products}"><tr><td colspan="9" class="muted">Товары не найдены.</td></tr></c:if>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
