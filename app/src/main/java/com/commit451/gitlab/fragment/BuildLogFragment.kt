package com.commit451.gitlab.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.widget.NestedScrollView
import com.commit451.gitlab.App
import com.commit451.gitlab.R
import com.commit451.gitlab.event.BuildChangedEvent
import com.commit451.gitlab.extension.getRawBuildUrl
import com.commit451.gitlab.extension.with
import com.commit451.gitlab.model.api.Build
import com.commit451.gitlab.model.api.Project
import com.commit451.gitlab.view.LabCoatSwipeRefreshLayout
import org.greenrobot.eventbus.Subscribe
import timber.log.Timber

/**
 * Shows the build log
 */
class BuildLogFragment : BaseFragment() {

    companion object {

        private const val KEY_PROJECT = "project"
        private const val KEY_BUILD = "build"

        fun newInstance(project: Project, build: Build): BuildLogFragment {
            val fragment = BuildLogFragment()
            val args = Bundle()
            args.putParcelable(KEY_PROJECT, project)
            args.putParcelable(KEY_BUILD, build)
            fragment.arguments = args
            return fragment
        }
    }

    private val swipeRefreshLayout: LabCoatSwipeRefreshLayout
        get() = requireNotNull(requireView().findViewById<LabCoatSwipeRefreshLayout>(R.id.swipeRefreshLayout))

    private val scrollView: NestedScrollView
        get() = requireNotNull(requireView().findViewById<NestedScrollView>(R.id.scrollView))

    private val buttonBottom: ImageView
        get() = requireNotNull(requireView().findViewById<ImageView>(R.id.buttonBottom))

    private val textLog: TextView
        get() = requireNotNull(requireView().findViewById<TextView>(R.id.textLog))

    private val buttonTop: ImageView
        get() = requireNotNull(requireView().findViewById<ImageView>(R.id.buttonTop))

    private val textMessage: TextView
        get() = requireNotNull(requireView().findViewById<TextView>(R.id.textMessage))

    private lateinit var project: Project
    private lateinit var build: Build

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        project = arguments?.getParcelable(KEY_PROJECT)!!
        build = arguments?.getParcelable(KEY_BUILD)!!
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_build_log, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        buttonTop.setOnClickListener {
            scrollView.smoothScrollTo(0, 0)
        }
        buttonBottom.setOnClickListener {
            scrollView.smoothScrollTo(0, Int.MAX_VALUE)
        }
        swipeRefreshLayout.setOnRefreshListener { loadData() }
        loadData()
        App.bus().register(this)
    }

    override fun onDestroyView() {
        App.bus().unregister(this)
        super.onDestroyView()
    }

    override fun loadData() {
        if (view == null) {
            return
        }

        swipeRefreshLayout.isRefreshing = true

        val url = build.getRawBuildUrl(App.get().getAccount().serverUrl!!, project)

        App.get().gitLab.getRaw(url)
                .with(this)
                .subscribe({
                    swipeRefreshLayout.isRefreshing = false
                    textLog.text = it
                }, {
                    Timber.e(it)
                    swipeRefreshLayout.isRefreshing = false
                    textMessage.visibility = View.VISIBLE
                })
    }

    @Suppress("unused")
    @Subscribe
    fun onBuildChanged(event: BuildChangedEvent) {
        if (build.id == event.build.id) {
            build = event.build
            loadData()
        }
    }
}
