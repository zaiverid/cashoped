package com.cashoped.ui.topup

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.cashoped.R
import com.cashoped.data.CatalogSeed
import com.cashoped.databinding.FragmentTopupGameBinding
import com.cashoped.model.Game

class TopUpGameFragment : Fragment() {

    private var _binding: FragmentTopupGameBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: GameAdapter
    private var currentGenre = "ALL"
    private var currentQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTopupGameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = GameAdapter(CatalogSeed.games) { game ->
            val intent = Intent(requireContext(), GameDetailActivity::class.java)
                .putExtra(GameDetailActivity.EXTRA_GAME_ID, game.id)
            startActivity(intent)
        }

        binding.rvGames.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvGames.adapter = adapter

        binding.chipGroupGenre.setOnCheckedStateChangeListener { _, checkedIds ->
            currentGenre = when (checkedIds.firstOrNull()) {
                R.id.chipMoba -> "MOBA"
                R.id.chipFps -> "FPS"
                R.id.chipRpg -> "RPG"
                R.id.chipCasual -> "CASUAL"
                else -> "ALL"
            }
            applyFilters()
        }

        binding.etSearchGame.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s?.toString().orEmpty()
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun applyFilters() {
        val filtered: List<Game> = CatalogSeed.games.filter { game ->
            val genreOk = currentGenre == "ALL" || game.genre == currentGenre
            val queryOk = currentQuery.isBlank() ||
                game.name.contains(currentQuery, ignoreCase = true) ||
                game.publisher.contains(currentQuery, ignoreCase = true)
            genreOk && queryOk
        }
        adapter.submitList(filtered)
        binding.tvEmptyGames.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.rvGames.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
