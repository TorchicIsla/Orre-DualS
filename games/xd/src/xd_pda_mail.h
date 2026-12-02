#ifndef XD_PDA_MAIL_H
#define XD_PDA_MAIL_H

#include <cstdint>
#include <string>
#include <utility>
#include <vector>

namespace xd::pdamail {

int Count();
void AppendTexts(std::vector<std::pair<uint32_t, std::string>>& texts);

}

extern "C" {
int PortXD_MailInstall(void);
int PortXD_MailDeliver(int k);
}

#endif
