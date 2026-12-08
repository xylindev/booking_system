<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${parametre.titre}" /> - ${date}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${ctx}/css/style.css" rel="stylesheet">
</head>
<body>
<div class="container py-4">
    <header class="d-flex align-items-center gap-3 mb-4">
        <img src="${ctx}/${parametre.logo}" alt="Logo" class="logo">
        <h1 class="h2 mb-0"><c:out value="${parametre.titre}" /></h1>
    </header>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h2 class="h4 mb-0">Planning du ${date}</h2>
        <a href="${ctx}/planning?annee=${date.year}&amp;mois=${date.monthValue}"
           class="btn btn-outline-primary">&laquo; Retour au mois</a>
    </div>

        <c:if test="${not empty param.erreur}">
        <div class="alert alert-danger"><c:out value="${param.erreur}" /></div>
    </c:if>
    <c:if test="${param.ok == '1'}">
        <div class="alert alert-success">Réservation enregistrée.</div>
    </c:if>

    <c:choose>
        <c:when test="${ouvert}">
            <div class="list-group">
                <c:forEach var="cr" items="${creneaux}">
                    <div class="list-group-item d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <span><strong>${cr.heure}</strong> — ${cr.placesRestantes} place(s) restante(s)</span>
                        <c:choose>
                            <c:when test="${cr.passe}">
                                <span class="badge text-bg-secondary">Passé</span>
                            </c:when>
                            <c:when test="${cr.complet}">
                                <span class="badge text-bg-danger">Complet</span>
                            </c:when>
                            <c:otherwise>
                                <form method="post" action="${ctx}/jour" class="d-flex gap-2">
                                    <input type="hidden" name="date" value="${date}">
                                    <input type="hidden" name="heure" value="${cr.heure}">
                                    <input type="number" name="nb" value="1" min="1"
                                           max="${parametre.nb_max_par_creneau}"
                                           class="form-control form-control-sm" style="width: 5rem">
                                    <button type="submit" class="btn btn-sm btn-primary">Réserver</button>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </div>
        </c:when>
        <c:otherwise>
            <div class="alert alert-secondary">Fermé ce jour-là.</div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>