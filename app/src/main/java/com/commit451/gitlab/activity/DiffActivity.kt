package com.commit451.gitlab.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.commit451.gitlab.App
import com.commit451.gitlab.R
import com.commit451.gitlab.adapter.DiffAdapter
import com.commit451.gitlab.extension.with
import com.commit451.gitlab.model.api.Diff
import com.commit451.gitlab.model.api.Project
import com.commit451.gitlab.model.api.RepositoryCommit
import com.commit451.gitlab.view.LabCoatSwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import timber.log.Timber

/**
 * Shows the lines of a commit aka the diff
 */
class DiffActivity : BaseActivity() {

    companion object {

        private const val EXTRA_PROJECT = "extra_project"
        private const val EXTRA_COMMIT = "extra_commit"

        fun newIntent(context: Context, project: Project, commit: RepositoryCommit): Intent {
            val intent = Intent(context, DiffActivity::class.java)
            intent.putExtra(EXTRA_PROJECT, project)
            intent.putExtra(EXTRA_COMMIT, commit)
            return intent
        }
    }

    private val toolbar: MaterialToolbar
        get() = requireNotNull(findViewById<MaterialToolbar>(R.id.toolbar))

    private val swipeRefreshLayout: LabCoatSwipeRefreshLayout
        get() = requireNotNull(findViewById<LabCoatSwipeRefreshLayout>(R.id.swipeRefreshLayout))

    private val listDiff: RecyclerView
        get() = requireNotNull(findViewById<RecyclerView>(R.id.listDiff))

    private val textMessage: TextView
        get() = requireNotNull(findViewById<TextView>(R.id.textMessage))

    private lateinit var adapterDiff: DiffAdapter

    private lateinit var project: Project
    private lateinit var commit: RepositoryCommit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diff)

        project = intent.getParcelableExtra(EXTRA_PROJECT)!!
        commit = intent.getParcelableExtra(EXTRA_COMMIT)!!

        toolbar.setNavigationIcon(R.drawable.ic_back_24dp)
        toolbar.setNavigationOnClickListener { onBackPressed() }
        toolbar.title = commit.shortId

        adapterDiff = DiffAdapter(commit, object : DiffAdapter.Listener {
            override fun onDiffClicked(diff: Diff) {

            }
        })
        listDiff.adapter = adapterDiff
        listDiff.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        swipeRefreshLayout.setOnRefreshListener { loadData() }

        loadData()
    }

    fun loadData() {
        textMessage.visibility = View.GONE
        swipeRefreshLayout.isRefreshing = true
        App.get().gitLab.getCommitDiff(project.id, commit.id)
                .with(this)
                .subscribe({
                    swipeRefreshLayout.isRefreshing = false
                    adapterDiff.setData(it)
                }, {
                    swipeRefreshLayout.isRefreshing = false
                    Timber.e(it)
                    textMessage.setText(R.string.connection_error)
                    textMessage.visibility = View.VISIBLE
                })
    }
}
