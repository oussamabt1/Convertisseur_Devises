package com.example.currencyconverter

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.currencyconverter.databinding.ActivityMainBinding
import java.util.Locale

/**
 * Écran unique : convertisseur de devises à taux fixes (pivot = euro).
 */
class MainActivity : AppCompatActivity() {

    // View Binding : accès type-safe aux vues de activity_main.xml
    private lateinit var binding: ActivityMainBinding

    // Taux de change pour 1 EUR (valeurs fixes, uniquement pour l'exercice)
    private val taux = mapOf(
        "EUR" to 1.0, "USD" to 1.17, "TND" to 3.40,
        "GBP" to 0.87, "JPY" to 172.50, "CAD" to 1.62
    )

    // Nombre maximal de caractères du montant saisi
    private val longueurMaxMontant = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initialiserSpinners()
        initialiserClavier()

        binding.btnConvertir.setOnClickListener { lancerConversion() }
        binding.btnInverser.setOnClickListener { inverserDevises() }
    }

    // ---------------------------------------------------------------
    // Spinners
    // ---------------------------------------------------------------

    /** Remplit les deux Spinner depuis R.array.devises (USD en source, EUR en cible). */
    private fun initialiserSpinners() {
        configurerSpinner(binding.spDeviseSource)
        configurerSpinner(binding.spDeviseCible)

        val devises = resources.getStringArray(R.array.devises)
        binding.spDeviseSource.setSelection(devises.indexOf("USD"))
        binding.spDeviseCible.setSelection(devises.indexOf("EUR"))
    }

    private fun configurerSpinner(spinner: Spinner) {
        val adapter = ArrayAdapter.createFromResource(
            this, R.array.devises, R.layout.spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    // ---------------------------------------------------------------
    // Clavier numérique
    // ---------------------------------------------------------------

    private fun initialiserClavier() {
        // Association de chaque touche à son caractère
        val touches: Map<Button, String> = mapOf(
            binding.btn0 to "0", binding.btn1 to "1", binding.btn2 to "2",
            binding.btn3 to "3", binding.btn4 to "4", binding.btn5 to "5",
            binding.btn6 to "6", binding.btn7 to "7", binding.btn8 to "8",
            binding.btn9 to "9", binding.btnPoint to "."
        )
        for ((bouton, caractere) in touches) {
            bouton.setOnClickListener { ajouterCaractere(caractere) }
        }
        binding.btnC.setOnClickListener { effacer() }
    }

    /** Ajoute un chiffre ou le point à la fin du montant en respectant les règles de gestion. */
    private fun ajouterCaractere(c: String) {
        val montantActuel = binding.tvMontant.text.toString()

        // Limite de 10 caractères
        if (montantActuel.length >= longueurMaxMontant) return
        // Un seul point décimal autorisé
        if (c == "." && montantActuel.contains(".")) return

        // Le « 0 » initial est remplacé par le premier chiffre (sauf si on tape le point : "0.")
        val nouveauMontant = if (montantActuel == "0" && c != ".") c else montantActuel + c
        binding.tvMontant.text = nouveauMontant
    }

    /** Touche « C » : montant remis à 0 et résultat vidé. */
    private fun effacer() {
        binding.tvMontant.text = getString(R.string.montant_initial)
        binding.tvResultat.text = ""
    }

    // ---------------------------------------------------------------
    // Conversion
    // ---------------------------------------------------------------

    /** Lit le montant et les devises, vérifie la saisie puis affiche le résultat arrondi à 2 décimales. */
    private fun lancerConversion() {
        val montant = binding.tvMontant.text.toString().toDoubleOrNull() ?: 0.0

        if (montant == 0.0) {
            Toast.makeText(this, R.string.erreur_montant_vide, Toast.LENGTH_SHORT).show()
            return
        }

        val source = binding.spDeviseSource.selectedItem.toString()
        val cible = binding.spDeviseCible.selectedItem.toString()
        val resultat = convertir(montant, source, cible)

        // Locale.US : garantit le point comme séparateur décimal
        binding.tvResultat.text = String.format(Locale.US, "%.2f", resultat)
    }

    /**
     * Convertit [montant] de [source] vers [cible] en passant par l'euro :
     * montantEnEuro = montant / taux(source) ; résultat = montantEnEuro * taux(cible).
     * Si source == cible, le résultat est égal au montant.
     */
    private fun convertir(montant: Double, source: String, cible: String): Double {
        if (source == cible) return montant
        val tauxSource = taux.getValue(source)
        val tauxCible = taux.getValue(cible)
        val montantEnEuro = montant / tauxSource
        return montantEnEuro * tauxCible
    }

    // ---------------------------------------------------------------
    // Inversion
    // ---------------------------------------------------------------

    /** Échange les devises source/cible et relance la conversion si un résultat est affiché. */
    private fun inverserDevises() {
        val positionSource = binding.spDeviseSource.selectedItemPosition
        val positionCible = binding.spDeviseCible.selectedItemPosition
        binding.spDeviseSource.setSelection(positionCible)
        binding.spDeviseCible.setSelection(positionSource)

        if (binding.tvResultat.text.isNotEmpty()) {
            lancerConversion()
        }
    }
}
