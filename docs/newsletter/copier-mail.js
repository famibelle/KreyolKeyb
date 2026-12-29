/* Le bouton « Copier la lettre » des versions mail de la newsletter.
 *
 * Il remplace le Ctrl+A / Ctrl+C du mode d'emploi, et surtout il le corrige :
 * Ctrl+A prend toute la page, donc le bouton lui-même et le fond. Ici la copie
 * ne porte que sur le tableau `#lettre`, c'est-à-dire exactement ce qui doit
 * arriver dans le message.
 *
 * Deux chemins, dans cet ordre, et c'est voulu :
 *
 * 1. Sélection du tableau puis `execCommand('copy')`. Déprécié, mais c'est le
 *    geste manuel que le propriétaire fait déjà, donc celui dont on sait qu'il
 *    colle correctement dans Gmail. Il marche aussi quand la page est ouverte
 *    depuis le disque (`file://`), où l'API moderne refuse d'écrire.
 * 2. `navigator.clipboard.write`, qui envoie le HTML du tableau et sa version
 *    texte. Utile le jour où `execCommand` disparaîtra.
 *
 * La sélection reste affichée après la copie : elle montre ce qui est parti,
 * et si les deux chemins échouent il ne reste qu'à faire Ctrl+C.
 */
(function () {
  var bouton = document.getElementById('copier-lettre');
  var lettre = document.getElementById('lettre');
  if (!bouton || !lettre) return;

  var libelle = bouton.textContent;
  var MER = '#0E6E76';
  var HIBISCUS = '#C94A3B';
  var minuteur;

  function dire(texte, reussi) {
    clearTimeout(minuteur);
    bouton.textContent = texte;
    bouton.style.background = reussi ? MER : HIBISCUS;
    minuteur = setTimeout(function () {
      bouton.textContent = libelle;
      bouton.style.background = MER;
    }, reussi ? 6000 : 10000);
  }

  function selectionner() {
    var selection = window.getSelection();
    if (!selection) return false;
    var plage = document.createRange();
    plage.selectNodeContents(lettre);
    selection.removeAllRanges();
    selection.addRange(plage);
    return true;
  }

  bouton.addEventListener('click', function () {
    var selectionnee = selectionner();

    if (selectionnee) {
      var copiee = false;
      try {
        copiee = document.execCommand('copy');
      } catch (e) {
        copiee = false;
      }
      if (copiee) {
        dire('✓ Copié : collez dans votre message (Ctrl+V)', true);
        return;
      }
    }

    if (navigator.clipboard && window.ClipboardItem) {
      var morceaux = {
        'text/html': new Blob([lettre.outerHTML], { type: 'text/html' }),
        'text/plain': new Blob([lettre.innerText || lettre.textContent], { type: 'text/plain' })
      };
      navigator.clipboard.write([new ClipboardItem(morceaux)]).then(
        function () { dire('✓ Copié : collez dans votre message (Ctrl+V)', true); },
        function () { dire('Copie refusée : faites Ctrl+C', false); }
      );
      return;
    }

    dire('Copie refusée : faites Ctrl+C', false);
  });
})();
