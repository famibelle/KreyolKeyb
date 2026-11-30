package com.example.kreyolkeyboard.carnet

import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import com.example.kreyolkeyboard.AccentTolerantMatcher

/**
 * Le mot de la carte, en gras dans sa phrase d'exemple.
 *
 * Repris de LuxKeyb (23 novembre 2026) : la carte montre sous la glose une
 * phrase où le mot est à l'œuvre, et rien n'y désignait le mot. Sur une
 * phrase de huit mots, il fallait la relire pour le retrouver.
 *
 * LuxKeyb suit les bornes que le LOD met lui-même en gras. Le kréyòl n'a pas
 * de dictionnaire qui en donne : ses phrases sont des extraits d'auteurs,
 * choisis par `Dictionnaires/generate_exemples.py`. Mais ce choix est
 * déterministe, et c'est lui qu'on rejoue : la phrase a été retenue parce
 * qu'un de ses mots, découpé par [MOT] et plié par [plier], vaut la forme de
 * la carte. Les mêmes règles ici retrouvent donc toujours ce mot-là, ce que
 * `ExemplesAssetTest` vérifie phrase par phrase sur l'actif livré.
 *
 * Une occurrence capitalisée ailleurs qu'en tête de phrase n'est pas mise en
 * gras, pour la raison qui la fait écarter du générateur : le kréyòl ne
 * capitalise que les noms propres, et « Viktò » dans une réplique n'est pas
 * le « viktò » de la carte.
 */
object VedetteExemple {

    /** Le découpage en mots de `generate_exemples.py` (`PATTERN_MOT`), à l'identique. */
    private val MOT = Regex("[a-zA-ZàáâäèéêëìíîïòóôöùúûüçñÀÁÂÄÈÉÊËÌÍÎÏÒÓÔÖÙÚÛÜÇÑ'’\\-]+")

    /** Le mot sans accents ni casse, comme le plie `TranslationDictionary` (et le `plier` du générateur). */
    private fun plier(mot: String): String = AccentTolerantMatcher.normalize(mot)

    /** Les positions, dans [phrase], des occurrences de [forme]. Vide si elle n'y est pas. */
    fun positions(phrase: String, forme: String): List<IntRange> {
        if (forme.isBlank()) return emptyList()
        val cible = plier(forme)
        return MOT.findAll(phrase).withIndex()
            .filter { (rang, m) -> !(rang > 0 && m.value.first().isUpperCase()) && plier(m.value) == cible }
            .map { it.value.range }
            .toList()
    }

    /**
     * [texte] avec [forme] en gras, là où elle apparaît dans [phrase]. [texte]
     * est ce qui s'affiche (la phrase entre guillemets) et contient [phrase] :
     * les positions sont décalées d'autant.
     */
    fun enGras(texte: String, phrase: String, forme: String): CharSequence {
        val debut = texte.indexOf(phrase)
        if (debut < 0) return texte
        val bornes = positions(phrase, forme)
        if (bornes.isEmpty()) return texte
        return SpannableString(texte).apply {
            for (b in bornes) setSpan(StyleSpan(Typeface.BOLD), debut + b.first, debut + b.last + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }
}
