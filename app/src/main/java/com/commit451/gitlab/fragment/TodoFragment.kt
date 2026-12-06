package com.commit451.gitlab.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.commit451.addendum.design.snackbar
import com.commit451.gitlab.App
import com.commit451.gitlab.R
import com.commit451.gitlab.adapter.BaseAdapter
import com.commit451.gitlab.model.api.Todo
import com.commit451.gitlab.navigation.Navigator
import com.commit451.gitlab.util.LoadHelper
import com.commit451.gitlab.view.LabCoatSwipeRefreshLayout
import com.commit451.gitlab.viewHolder.TodoViewHolder
import com.google.android.material.snackbar.Snackbar

class TodoFragment : BaseFragment() {

    companion object {

        private const val EXTRA_MODE = "extra_mode"

        const val MODE_TODO = 0
        const val MODE_DONE = 1

        fun newInstance(mode: Int): TodoFragment {
            val args = Bundle()
            args.putInt(EXTRA_MODE, mode)

            val fragment = TodoFragment()
            fragment.arguments = args
            return fragment
        }
    }

    private val root: FrameLayout
        get() = requireNotNull(requireView().findViewById<FrameLayout>(R.id.root))

    private val swipeRefreshLayout: LabCoatSwipeRefreshLayout
        get() = requireNotNull(requireView().findViewById<LabCoatSwipeRefreshLayout>(R.id.swipeRefreshLayout))

    private val listTodos: RecyclerView
        get() = requireNotNull(requireView().findViewById<RecyclerView>(R.id.listTodos))

    private val textMessage: TextView
        get() = requireNotNull(requireView().findViewById<TextView>(R.id.textMessage))

    private lateinit var adapter: BaseAdapter<Todo, TodoViewHolder>
    private lateinit var loadHelper: LoadHelper<Todo>

    private var mode: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mode = arguments?.getInt(EXTRA_MODE)!!
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_todo, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BaseAdapter(
                onCreateViewHolder = { parent, _ ->
                    val viewHolder = TodoViewHolder.inflate(parent)
                    viewHolder.itemView.setOnClickListener {
                        val todo = adapter.items[viewHolder.adapterPosition]
                        val targetUrl = todo.targetUrl
                        if (targetUrl != null) {
                            Navigator.navigateToUrl(baseActivty, targetUrl, App.get().getAccount())
                        } else {
                            root.snackbar(R.string.not_a_valid_url, Snackbar.LENGTH_SHORT)
                        }
                    }
                    viewHolder
                },
                onBindViewHolder = { viewHolder, _, item -> viewHolder.bind(item) }
        )
        loadHelper = LoadHelper(
                lifecycleOwner = this,
                recyclerView = listTodos,
                baseAdapter = adapter,
                swipeRefreshLayout = swipeRefreshLayout,
                errorOrEmptyTextView = textMessage,
                loadInitial = {
                    when (mode) {
                        MODE_TODO -> {
                            gitLab.getTodos(Todo.STATE_PENDING)
                        }
                        MODE_DONE -> {
                            gitLab.getTodos(Todo.STATE_DONE)
                        }
                        else -> throw IllegalStateException("$mode is not defined")
                    }
                },
                loadMore = {
                    gitLab.loadAnyList(it)
                }
        )

        loadData()
    }

    override fun loadData() {
        loadHelper.load()
    }
}
