// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.glass

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.SoftwareKeyboardControllerCompat
import androidx.fragment.app.Fragment
import org.schabi.newpipe.R
import org.schabi.newpipe.databinding.FragmentGlassHomeBinding
import org.schabi.newpipe.databinding.GlassServiceBinding
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.util.NavigationHelper
import org.schabi.newpipe.util.ServiceHelper

/** The same query can be tried on another service without changing the selected service. */
class GlassHomeFragment : Fragment(R.layout.fragment_glass_home) {
    private var library: MomentLibrary? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentGlassHomeBinding.bind(view)
        val host = requireActivity() as AppCompatActivity
        val manager = host.supportFragmentManager
        val selected = ServiceHelper.getSelectedServiceId(host)

        fun search(id: Int) {
            if (isResumed && !manager.isStateSaved) {
                NavigationHelper.openSearchFragment(manager, id, binding.query.text.toString().trim())
            }
        }

        binding.submit.contentDescription = getString(R.string.glass_search_on, ServiceHelper.getNameOfServiceById(selected))
        binding.submit.setOnClickListener { search(selected) }
        binding.query.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEARCH) {
                search(selected)
                true
            } else {
                false
            }
        }

        // Only the chosen service receives the query. The other rows are local shortcuts.
        NewPipe.getServices().sortedBy { it.serviceId != selected }.forEach { service ->
            val row = GlassServiceBinding.inflate(layoutInflater, binding.services, false).root
            row.text = service.serviceInfo.name
            row.contentDescription = getString(R.string.glass_search_on, row.text)
            row.setCompoundDrawablesRelativeWithIntrinsicBounds(
                ServiceHelper.getIcon(service.serviceId),
                0,
                R.drawable.ic_glass_arrow,
                0
            )
            row.setOnClickListener { search(service.serviceId) }
            binding.services.addView(row)
        }

        binding.history.setOnClickListener { NavigationHelper.openStatisticFragment(manager) }
        binding.downloads.setOnClickListener { NavigationHelper.openDownloads(host) }
        library = MomentLibrary(host)
        binding.moments.setOnClickListener { library?.show(null, null) }
    }

    override fun onPause() {
        view?.findFocus()?.let {
            SoftwareKeyboardControllerCompat(it).hide()
            it.clearFocus()
        }
        super.onPause()
    }

    override fun onDestroyView() {
        library?.dismiss()
        library = null
        super.onDestroyView()
    }
}
