# PayMesh UI integration

The app uses the Compose source, fonts, visual components and screen layouts from mousammohan/paymeshui revision 427709d27a5d318ba3784db67a25223a3c99c089. This is a native Android implementation. The welcome pages retain their original illustrations, motion and page counter. Screen numbers identify the routes and test tags.

The original UI project included generated examples of completed payments, sample recipients and balances, a fake QR picker and timed outcomes. The integration replaces those dependencies with the PayMesh encrypted repository, live CameraX frames, the Android image picker, contacts, the system call activity and explicit message sharing.

The hero shows attempts recorded this week, excluding failed and cancelled records. The weekly chart uses the same data from Monday in local time. An empty week has zero dots. The mini statement displays up to five local records. Only your bank can show the balance or account statement.

The bottom bar keeps Home, History, a raised scanner and Settings. Balance is available through Home. Quick actions open from the empty waiting tile. The Settings photo picker stores a resized private JPEG on the device. Settings also include bank service preferences, payment limits, mask controls and safety help.
