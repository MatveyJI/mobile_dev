package ru.rut.democamera.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import ru.rut.democamera.R
import ru.rut.democamera.ui.utils.ViewModelFactory
import ru.rut.democamera.data.model.MediaFile
import ru.rut.democamera.databinding.FragmentGalleryBinding

class GalleryFragment : Fragment() {
    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: GalleryAdapter
    private val mediaList = mutableListOf<MediaFile>()

    private lateinit var viewModel: GalleryViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory(requireActivity().application)
        viewModel = ViewModelProvider(this, factory)[GalleryViewModel::class.java]

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top, bottom = systemBars.bottom)
            insets
        }

        binding.backBtn.setOnClickListener {
            findNavController().popBackStack()
        }

        setupRecyclerView()
        observeData()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadMedia()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = GridLayoutManager(context, 3)

        adapter = GalleryAdapter(mediaList) { media ->
            val bundle = Bundle().apply {
                putString("uri", media.uri.toString())
                putBoolean("is_video", media.isVideo)
            }
            findNavController().navigate(
                R.id.action_galleryFragment_to_mediaViewerFragment,
                bundle
            )
        }
        binding.recyclerView.adapter = adapter
    }

    private fun observeData() {
        viewModel.mediaList.observe(viewLifecycleOwner) { files ->
            mediaList.clear()
            mediaList.addAll(files)
            adapter.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}