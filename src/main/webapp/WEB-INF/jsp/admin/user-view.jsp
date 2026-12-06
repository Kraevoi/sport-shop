<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Пользователь"/>
<c:set var="nav" value="admin"/>
<c:set var="sub" value="users"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>
<%@ include file="/WEB-INF/jsp/fragments/admin-nav.jspf" %>

<p class="crumbs"><a href="${ctx}/admin/users">Пользователи</a> / <c:out value="${target.fullName}"/></p>

<div class="cols">
    <section class="panel">
        <h1><c:out value="${target.fullName}"/></h1>
        <dl class="facts">
            <dt>E-mail</dt><dd><c:out value="${target.email}"/></dd>
            <dt>Телефон</dt><dd><c:out value="${target.phone}"/></dd>
            <dt>Страна</dt><dd><c:out value="${target.country}"/></dd>
            <dt>Город</dt><dd><c:out value="${target.city}"/></dd>
            <dt>Роль</dt><dd>${target.admin ? 'администратор' : 'покупатель'}</dd>
            <dt>Статус</dt><dd><span class="res ${target.blocked ? 'loss' : 'win'}">${target.blocked ? 'заблокирован' : 'активен'}</span></dd>
            <dt>Регистрация</dt><dd><fmt:formatDate value="${target.createdAt}" pattern="dd.MM.yyyy HH:mm"/></dd>
            <dt>Заказов</dt><dd>${orders.size()}</dd>
        </dl>
        <c:if test="${target.id != user.id}">
            <div class="btnrow">
                <form method="post" action="${ctx}/admin/users/block" class="inline">
                    <input type="hidden" name="id" value="${target.id}">
                    <input type="hidden" name="fromView" value="1">
                    <input type="hidden" name="blocked" value="${target.blocked ? 0 : 1}">
                    <button type="submit" class="btn">${target.blocked ? 'Разблокировать' : 'Заблокировать'}</button>
                </form>
                <form method="post" action="${ctx}/admin/users/delete" class="inline"
                      onsubmit="return confirm('Удалить пользователя? Действие нельзя отменить.');">
                    <input type="hidden" name="id" value="${target.id}">
                    <button type="submit" class="btn danger">Удалить</button>
                </form>
            </div>
        </c:if>
    </section>

    <section class="panel">
        <h2>Заказы пользователя</h2>
        <c:choose>
            <c:when test="${empty orders}"><p class="muted">Заказов нет.</p></c:when>
            <c:otherwise>
                <c:forEach var="o" items="${orders}">
                    <details class="order">
                        <summary>
                            <span>Заказ №${o.id} от <fmt:formatDate value="${o.createdAt}" pattern="dd.MM.yyyy"/></span>
                            <strong><fmt:formatNumber value="${o.total}" minFractionDigits="0" maxFractionDigits="2"/> ₽</strong>
                        </summary>
                        <table class="table compact">
                            <tbody>
                            <c:forEach var="i" items="${o.items}">
                                <tr>
                                    <td><c:out value="${i.productName}"/>, <c:out value="${i.size == 'ONE' ? 'единый' : i.size}"/></td>
                                    <td>${i.quantity} × <fmt:formatNumber value="${i.price}" minFractionDigits="0" maxFractionDigits="2"/> ₽</td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </details>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
