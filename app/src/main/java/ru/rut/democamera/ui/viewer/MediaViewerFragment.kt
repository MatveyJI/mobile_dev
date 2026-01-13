package ru.rut.democamera.ui.viewer

import android.app.Activity
import android.app.RecoverableSecurityException
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.MediaController
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import ru.rut.democamera.ui.viewer.MediaViewerViewModel
import ru.rut.democamera.ui.utils.ViewModelFactory
import ru.rut.democamera.databinding.FragmentMediaViewerBinding

class MediaViewerFragment : Fragment() {
    private var _binding: FragmentMediaViewerBinding? = null
    private val binding get() = _binding!!
    private var currentUri: Uri? = null
    private var isVideo = false

    private lateinit var viewModel: MediaViewerViewModel

    private val deleteRequestLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentUri?.let { viewModel.deleteFile(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            currentUri = Uri.parse(it.getString(ARG_URI))
            isVideo = it.getBoolean(ARG_IS_VIDEO)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMediaViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory(requireActivity().application)
        viewModel = ViewModelProvider(this, factory)[MediaViewerViewModel::class.java]

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.backBtn.updatePadding(top = systemBars.top)
            binding.deleteBtn.updatePadding(top = systemBars.top)
            insets
        }

        if (isVideo) setupVideoPlayer() else setupImageViewer()

        binding.backBtn.setOnClickListener { findNavController().popBackStack() }

        binding.deleteBtn.setOnClickListener {
            currentUri?.let { uri -> viewModel.deleteFile(uri) }
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.deleteState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is MediaViewerViewModel.DeleteState.Success -> {
                    Toast.makeText(context, "Файл удален", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
                is MediaViewerViewModel.DeleteState.PermissionRequired -> {
                    val intentSender = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        (state.exception as? RecoverableSecurityException)?.userAction?.actionIntent?.intentSender
                    } else null

                    if (intentSender != null) {
                        deleteRequestLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                    } else {
                        Toast.makeText(context, "Ошибка доступа", Toast.LENGTH_SHORT).show()
                    }
                }
                is MediaViewerViewModel.DeleteState.Error -> {
                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupImageViewer() {
        binding.videoView.visibility = View.GONE
        binding.imageView.visibility = View.VISIBLE
        Glide.with(this).load(currentUri).into(binding.imageView)
    }

    private fun setupVideoPlayer() {
        binding.imageView.visibility = View.GONE
        binding.videoView.visibility = View.VISIBLE
        val videoView = binding.videoView
        videoView.setZOrderMediaOverlay(true)
        videoView.setVideoURI(currentUri)
        val mediaController = MediaController(requireContext())
        mediaController.setAnchorView(videoView)
        videoView.setMediaController(mediaController)
        videoView.setOnPreparedListener { mp ->
            mp.start()
            videoView.post { mediaController.show(3000) }
        }
        videoView.setOnClickListener { mediaController.show() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.videoView.stopPlayback()
        _binding = null
    }

    companion object {
        private const val ARG_URI = "uri"
        private const val ARG_IS_VIDEO = "is_video"
    }
}