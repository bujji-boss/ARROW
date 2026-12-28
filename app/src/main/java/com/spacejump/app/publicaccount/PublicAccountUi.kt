package com.spacejump.app.publicaccount

import android.text.InputType
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spacejump.app.data.AppSettings
import com.spacejump.app.service.SpaceJumpService
import kotlinx.coroutines.launch

object PublicAccountUi {
    fun show(activity: AppCompatActivity, onChange: () -> Unit = {}) {
        val account=PublicAccount(activity)
        if(account.signedIn()) {
            MaterialAlertDialogBuilder(activity).setTitle("ARROW Public account")
                .setMessage("Signed in. Free requests are quota limited; no API key is needed.")
                .setPositiveButton("Sign out") { _,_->
                    AppSettings(activity).wakeByName=false
                    SpaceJumpService.instance?.stopSession();SpaceJumpService.instance?.wakeChanged();account.clear();onChange()
                }
                .setNeutralButton("Delete account") { _,_->
                    MaterialAlertDialogBuilder(activity).setTitle("Delete ARROW account?")
                        .setMessage("This removes your online login. Local settings and memory stay on this device.")
                        .setNegativeButton("Cancel",null).setPositiveButton("Delete") { _,_->
                            activity.lifecycleScope.launch { runCatching { account.deleteAccount() }.onSuccess { AppSettings(activity).wakeByName=false;SpaceJumpService.instance?.stopSession();SpaceJumpService.instance?.wakeChanged();onChange() }.onFailure{Toast.makeText(activity,it.message?:"Could not delete account",Toast.LENGTH_LONG).show()} }
                        }.show()
                }.setNegativeButton("Close",null).show();return
        }
        if(PublicAccount.endpoint==null) { MaterialAlertDialogBuilder(activity).setTitle("ARROW Public Beta").setMessage("The public AI server is not configured. This is a developer build.").setPositiveButton("OK",null).show();return }
        val panel=LinearLayout(activity).apply { orientation=LinearLayout.VERTICAL;setPadding(30,12,30,12) }
        val email=EditText(activity).apply { hint="Email address";isSingleLine=true;inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS }
        val password=EditText(activity).apply { hint="Password (12+ characters for signup)";isSingleLine=true;inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD }
        val notice=TextView(activity).apply { text="Free, quota-limited email-only beta. The ARROW server processes account requests and AI task data (screen text and, when supported, screenshots); Cloudflare Workers AI handles AI inference. Existing excluded-app and protected-screen guards stay active. Do not use private or sensitive screens. Speech may use Android's recognizer or the downloaded on-device models. No SMS or paid fallback." }
        val accepted=CheckBox(activity).apply { text="I understand and consent to this cloud processing" }
        panel.addView(notice);panel.addView(email);panel.addView(password);panel.addView(accepted)
        val dialog=MaterialAlertDialogBuilder(activity).setTitle("Sign in to ARROW").setView(panel).setPositiveButton("Sign in",null).setNeutralButton("Sign up",null).setNegativeButton("Cancel",null).create()
        fun act(action:suspend()->Unit,message:String,close:Boolean) {
            dialog.getButton(-1).isEnabled=false;dialog.getButton(-3).isEnabled=false
            activity.lifecycleScope.launch {
                try{action();Toast.makeText(activity,message,Toast.LENGTH_LONG).show();if(close)dialog.dismiss();onChange()}catch(e:kotlinx.coroutines.CancellationException){throw e}catch(e:Exception){Toast.makeText(activity,e.message?:"ARROW account unavailable",Toast.LENGTH_LONG).show()}finally {dialog.getButton(-1)?.isEnabled=true;dialog.getButton(-3)?.isEnabled=true}
            }
        }
        dialog.setOnShowListener {
            dialog.getButton(-1).setOnClickListener{act({account.signIn(email.text.toString(),password.text.toString(),accepted.isChecked)},"Signed in",true)}
            dialog.getButton(-3).setOnClickListener{act({account.signUp(email.text.toString(),password.text.toString(),accepted.isChecked)},"Check your email to verify your account, then sign in",false)}
        }
        val extra=TextView(activity).apply{text="Resend verification email / reset password";setPadding(0,16,0,10);setOnClickListener{MaterialAlertDialogBuilder(activity).setItems(arrayOf("Resend verification email","Reset password")){_,which->
            act({if(which==0)account.resend(email.text.toString(),password.text.toString()) else account.reset(email.text.toString())},"Check your inbox",false)
        }.show()}}
        panel.addView(extra);dialog.show()
    }
}
